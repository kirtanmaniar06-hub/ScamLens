"""Sign data offline. Supply an external encrypted Ed25519 PEM, never a repo key."""
import argparse, getpass, hashlib, json, re, time
from pathlib import Path
from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey

def encode(x):
    return json.dumps(x, sort_keys=True, separators=(',',':')).encode('ascii')

def sign(key, key_id, version, issued, expires, rows):
    if not isinstance(key,Ed25519PrivateKey) or not re.fullmatch('[a-zA-Z0-9_-]{1,32}',key_id):
        raise ValueError('invalid signer')
    if not (0 < version < 2**63 and 0 < issued < expires < 2**63):
        raise ValueError('version or time window')
    if not isinstance(rows,list) or not 1 <= len(rows) <= 5000:
        raise ValueError('invalid registry')
    seen=set()
    for row in rows:
        if set(row)!={'entity','kind','value'} or row['kind'] not in ('domain','header'):
            raise ValueError('unsupported rule')
        for value in (row['entity'],row['value']):
            if not re.fullmatch('[a-zA-Z0-9_.-]{1,128}',value):
                raise ValueError('invalid token')
        pair=(row['kind'],row['value'].lower())
        if pair in seen:
            raise ValueError('duplicate indicator')
        seen.add(pair)
    payload=encode(rows)
    if len(payload)>1048576:
        raise ValueError('too large')
    manifest=encode(dict(engine=1,expires=expires,file='registry.json',issued=issued,
                         key=key_id,length=len(payload),schema=1,
                         sha256=hashlib.sha256(payload).hexdigest(),version=version))
    return {'manifest.json':manifest,'manifest.sig':key.sign(manifest),'registry.json':payload}

if __name__=='__main__':
    p=argparse.ArgumentParser()
    for name in ['pem','registry','out']:p.add_argument(name,type=Path)
    p.add_argument('--key-id',required=True)
    for name in ['version','expires']:p.add_argument('--'+name,type=int,required=True)
    a=p.parse_args()
    key=serialization.load_pem_private_key(a.pem.read_bytes(),getpass.getpass('PEM passphrase ').encode())
    files=sign(key,a.key_id,a.version,int(time.time()),a.expires,json.loads(a.registry.read_text()))
    a.out.mkdir(exist_ok=False)
    for name,data in files.items():(a.out/name).write_bytes(data)
