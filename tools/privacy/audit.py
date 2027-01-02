"""Fail closed. No matched values or private file contents in diagnostics."""
import argparse
import json
import re
import subprocess
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ANDROID = '{http://schemas.android.com/apk/res/android}'
DOMAINS = set('root file database sharedpref external device_root device_file device_database device_sharedpref'.split())
GUARDS = {
    'android.service.notification.NotificationListenerService':'android.permission.BIND_NOTIFICATION_LISTENER_SERVICE',
    'android.accessibilityservice.AccessibilityService':'android.permission.BIND_ACCESSIBILITY_SERVICE',
    'android.telecom.CallScreeningService':'android.permission.BIND_SCREENING_SERVICE'
}
SECRET = re.compile(rb'-----BEGIN (?:RSA |EC |OPENSSH |ENCRYPTED )?PRIVATE KEY-----|gh[pousr]_[A-Za-z0-9]{30,}|github_pat_[A-Za-z0-9_]{40,}|AKIA[A-Z0-9]{16}|AIza[\w-]{35}|(?i:(?:api_key|password|auth_token)\s*[:=]\s*["\x27][^"\x27\s]{10,})')

def inspect(manifest, backup, deps, policy, variant='release'):
    if variant not in ('release', 'debug'):
        raise ValueError('unknown variant')
    allowed = set(policy['dependencies'])
    exports = dict(policy['exports'])
    if variant == 'debug':
        allowed.update(policy['debug_dependencies'])
        exports.update(policy['debug_exports'])
    errors = set()
    app = manifest.find('application')
    if app is None or manifest.tag != 'manifest':
        raise ValueError('manifest')
    for node in manifest:
        if node.tag.startswith('uses-permission') and node.get(ANDROID+'name') not in policy['permissions']:
            errors.add('unapproved permission')
        if node.tag == 'queries':
            errors.add('package visibility requires review')
    if (app.get(ANDROID+'allowBackup') != 'false' or app.get(ANDROID+'fullBackupContent') != 'false'
            or app.get(ANDROID+'dataExtractionRules') != '@xml/private_data' or app.get(ANDROID+'backupAgent')):
        errors.add('backup configuration')
    if backup.tag != 'data-extraction-rules':
        errors.add('invalid backup file')
    for tag in ['cloud-backup','device-transfer']:
        rules = backup.findall(tag)
        if (len(rules) != 1 or len(rules[0]) != len(DOMAINS) or {n.get('domain') for n in rules[0] if n.tag=='exclude' and n.get('path')=='.'} != DOMAINS):
            errors.add('missing exclusions for '+tag)
    for node in app:
        name = node.get(ANDROID+'name','')
        if name.startswith('.'):
            name = 'app.scamlens.android'+name
        if re.search('analytics|appsflyer|admob|crashlytics|mixpanel',ET.tostring(node,encoding='unicode'),re.I):
            errors.add('tracking component')
        guard = node.get(ANDROID+'permission','')
        exported = node.get(ANDROID+'exported')
        if exported not in (None, 'true', 'false'):
            errors.add('unresolved export')
        if exported=='true' or (exported is None and node.find('intent-filter') is not None):
            if exports.get(name)!=guard:
                errors.add('unapproved export or changed guard')
        if node.tag=='service':
            if name.endswith('.ParserService') and (node.get(ANDROID+'isolatedProcess')!='true' or exported!='false'):
                errors.add('parser isolation')
            for action in node.findall('intent-filter/action'):
                key = action.get(ANDROID+'name')
                if key in GUARDS and (guard!=GUARDS[key] or policy['services'].get(name)!=key):
                    errors.add('sensitive service')
    if not deps:
        errors.add('missing dependency graph')
    for dep in deps:
        if not re.fullmatch(r'[\w.-]+:[\w.-]+:[\w.+-]+',dep):
            errors.add('malformed dependency')
        elif dep not in allowed:
            category = ('analytics' if re.search('analytics|mixpanel|appsflyer|crashlytics',dep,re.I)
                        else 'network' if re.search('okhttp|ktor|retrofit|volley|cronet',dep,re.I) else 'dependency')
            errors.add('unapproved '+category+' '+dep)
    return errors

def run():
    p=argparse.ArgumentParser()
    p.add_argument('base')
    a=p.parse_args()
    policy=json.loads(Path(__file__).with_name('policy.json').read_text())
    changed=subprocess.check_output(['git','diff','--no-ext-diff','--no-textconv','-U0',a.base,'HEAD','--'])
    errors=set()
    if any(line.startswith(b'+') and SECRET.search(line) for line in changed.splitlines()):
        errors.add('possible credential in changed lines (redacted)')
    for variant in ('debug','release'):
        directory=Path('app/build/intermediates/merged_manifests')/variant
        paths=list(directory.rglob('AndroidManifest.xml'))
        if len(paths)!=1:
            raise ValueError('expected one merged manifest')
        resources=list(Path('app/src').glob('*/res/xml*/private_data.xml'))
        if resources!=[Path('app/src/main/res/xml/private_data.xml')]:
            raise ValueError('missing or overridden backup XML')
        deps=(Path('app/build/privacy')/(variant+'.txt')).read_text().splitlines()
        issues=inspect(ET.parse(paths[0]).getroot(),ET.parse(resources[0]).getroot(),deps,policy,variant)
        errors.update(variant+' '+msg for msg in issues)
    for item in sorted(errors):
        print('privacy-audit:',item)
    return int(bool(errors))

if __name__=='__main__':
    try:
        sys.exit(run())
    except Exception as exc:
        sys.exit('privacy-audit: invalid or missing input ('+type(exc).__name__+')')
