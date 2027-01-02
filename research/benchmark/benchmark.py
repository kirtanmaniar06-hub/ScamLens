"""Offline C1–C6 rules benchmark. Inputs are always data, never opened as links."""
import argparse, base64, collections, hashlib, json, re, subprocess
from pathlib import Path
from datetime import datetime

VERDICTS = dict(HighRiskContradiction='High Risk Contradiction', CautionVerify='Caution — Verify',
                VerifiedOfficialMatch='Verified Official Match', InsufficientEvidence='Insufficient Evidence')
ALERT, CAUTION, OFFICIAL, ABSTAIN = VERDICTS.values()
SCAM, TRANSACTION, PROMO, UNKNOWN = ('Confirmed Scam','Benign Transactional',
                                    'Benign Promotional','Ambiguous-Insufficient Evidence')
BENIGN = (TRANSACTION,PROMO)

def check(ok, reason):
    if not ok:
        raise ValueError(reason)

def digest(p):
    return hashlib.sha256(p.read_bytes()).hexdigest()

def read(p):
    result={}
    with p.open(encoding='utf-8-sig') as f:
        for line in f:
            row=json.loads(line)
            key=row['case_id']
            check(re.fullmatch('[A-Za-z0-9_-]{1,80}',key) and key not in result,'bad or duplicate case ID')
            result[key]=row
    check(result,'empty input')
    return result

def authorize(cases):
    groups={}
    dates={name:[] for name in ['development','validation','test']}
    for row in cases:
        check(row.get('authenticity')=='authentic' and row.get('split') in dates,'unapproved research input')
        split=row['split']
        dates[split].append(datetime.strptime(row['collection_period'],'%Y-%m'))
        check(row['authenticity']=='authentic' and row['benchmark_eligible'] is True
              and row['review_status']=='approved' and row['agreement_status'] in ('agreed','adjudicated')
              and (row.get('licence_ref') or row.get('consent_ref')) and row.get('label_basis')
              and row['ground_truth'] in (*BENIGN,SCAM,UNKNOWN),'unapproved case')
        check(isinstance(row['is_hard_negative'],bool) and (not row['is_hard_negative'] or
              (row['ground_truth'] in BENIGN and row.get('hard_negative_reason'))),'invalid hard negative')
        for field in ['campaign_id','duplicate_group','translation_group','sender_group','domain_group']:
            values=[row.get(field)]+[e.get(field) for e in row['evidence'] if e.get(field)]
            check(values[0] and values[0]!='unknown','missing group')
            for value in values:
                if value=='not_applicable' and field in ('sender_group','domain_group'):
                    continue
                check(groups.setdefault((field,value),split)==split,'split leakage')
    check(all(dates.values()) and max(dates['development'])<min(dates['validation'])
          and max(dates['validation'])<min(dates['test']),'missing or overlapping periods')

def rate(n,d):
    return {'n':n,'total':d,'rate':n/d if d else None}

def metrics(rows):
    labels=lambda row: row['ground_truth']
    count=lambda rs,v: sum(r['verdict']==v for r in rs)
    scams=[r for r in rows if labels(r)==SCAM]
    benign=[r for r in rows if labels(r) in BENIGN]
    hard=[r for r in benign if r['is_hard_negative']]
    tp,fp=count(scams,ALERT),count(benign,ALERT)
    by_class={}
    for label in (SCAM,*BENIGN,UNKNOWN):
        selected=[r for r in rows if labels(r)==label]
        by_class[label]=rate(count(selected,ABSTAIN),len(selected))
    return dict(precision=rate(tp,tp+fp),recall=rate(tp,len(scams)),false_alarm=rate(fp,len(benign)),
                hard_false_alarm=rate(count(hard,ALERT),len(hard)),false_official=count(scams,OFFICIAL),
                caution=count(rows,CAUTION),coverage=rate(len(rows)-count(rows,ABSTAIN),len(rows)),abstention=by_class)

def encode(value):
    return base64.b64encode(value.encode()).decode()

def score(args):
    d=args.dataset
    paths=[d/'cases.jsonl',d/'inputs.jsonl']
    cases,inputs=map(read,paths)
    check(cases.keys()==inputs.keys(),'unpaired case')
    research=args.mode=='research'
    evidence_ids=set()
    for k,row in cases.items():
        for e in row['evidence']:
            check(e.get('case_id',k)==k and e['evidence_id'] and e['evidence_id'] not in evidence_ids,'invalid evidence linkage')
            evidence_ids.add(e['evidence_id'])
        check(row['language']==inputs[k]['language'],'language mismatch')
        check(not {'expected_verdict','ground_truth','expected_rule_ids'}.intersection(inputs[k]),'label leakage')
        if not research:
            check(row['authenticity']=='synthetic' and row['expected_verdict'] in VERDICTS.values(),'fixtures required')
    hashes={p.name:digest(p) for p in paths}
    if research:
        authorize(list(cases.values()))
        for k,row in cases.items():
            record=inputs[k]
            if record['pair_basis']=='verified':
                check(record.get('evidence_id') and any(
                    e['evidence_id']==record['evidence_id'] and e['pair_basis']=='verified'
                    for e in row['evidence']), 'pair linkage required')
        freeze=json.loads((d/'freeze.json').read_text())
        check(freeze['hashes']==hashes and freeze['alert']==ALERT and 0<=freeze['max_fpr']<1
              and freeze['runner_sha256']==digest(args.jar),'frozen contract mismatch')
    requests={}
    unsupported=collections.Counter()
    for k,row in cases.items():
        if research and row['split']!='test':continue
        if args.case and k!=args.case:continue
        supported=('C3','C4') if research else ('C1','C2','C3','C4','C5','C6')
        if row['primary_family'] not in supported:
            unsupported[row['primary_family']]+=1
            continue
        inp=inputs[k]
        obs=inp['observation']
        uri=''
        if inp['pair_basis'] in (('verified',) if research else ('scenario',)):
            uri=(obs.get('uri') if research else obs.get('uri_defanged')) or ''
            if not research:uri=uri.replace('upi[:]//','upi://',1)
        else:
            check(inp['pair_basis'] in ('missing','unrelated'),'invalid linkage')
        # Only simulation outputs, never case annotations, context or family IDs.
        simulation = not research and inp['pair_basis']=='scenario'
        fields=[inp.get('channel') or ''] + [
            (obs.get(field) or '') if simulation else ''
            for field in ('channel_id','registry','url','ascii_host','authority',
                          'filename','simulated_static_result')]
        mode='simulation' if not research else 'upi'
        requests[k]='\t'.join([k,mode,*map(encode,[inp['message'],uri,*fields])])+'\n'
    check(requests,'no supported cases')
    run=subprocess.run(['java','-jar',str(args.jar)],input=''.join(requests.values()),text=True,
                       capture_output=True,timeout=120,check=True)
    results={}
    for line in run.stdout.splitlines():
        k,v,state,ns,rules=line.split('\t')
        check(k in requests and k not in results,'unexpected prediction')
        row=cases[k]
        result=dict(case_id=k,verdict=VERDICTS[v],status=state,ns=int(ns),rules=rules,
                    family=row['primary_family'],language=row['language'])
        if research:
            result.update(ground_truth=row['ground_truth'],is_hard_negative=row['is_hard_negative'])
        else:
            expected=row.get('expected_rule_ids')
            result['matched']=(row['expected_verdict']==VERDICTS[v] and
                               (expected is None or sorted(expected)==list(filter(None,rules.split(',')))))
        if not research and row['primary_family'] not in ('C3','C4') and state=='missing':
            result['status']='not_applicable'
        results[k]=result
    check(results.keys()==requests.keys(),'missing prediction')
    rows=list(results.values())
    summary=dict(mode=args.mode,dataset_hashes=hashes,runner_sha256=digest(args.jar),revision=args.revision,
                 rule_version=args.rules,evaluated=len(rows),unsupported=dict(unsupported),
                 parsing=dict(collections.Counter(r['status'] for r in rows)))
    def compute(group):
        if research:return metrics(group)
        return rate(sum(r['matched'] for r in group),len(group))
    summary['overall']=compute(rows)
    if args.mode=='regression':
        summary['breakdown']=[dict(family=f,language=l,verdict=v,matched=m,count=n)
            for (f,l,v,m),n in sorted(collections.Counter(
                (r['family'],r['language'],r['verdict'],r['matched']) for r in rows).items())]
    summary['verdict_counts']=dict(collections.Counter(r['verdict'] for r in rows))
    for field in ('language','family'):
        summary[field]={x:compute([r for r in rows if r[field]==x]) for x in sorted({r[field] for r in rows})}
    if not research:
        summary['mismatches'] = dict(collections.Counter(
            cases[r['case_id']]['expected_verdict'] + ' -> ' + r['verdict']
            for r in rows if not r['matched']))
    if research:
        actual=summary['overall']['false_alarm']['rate']
        summary['meets_budget']=actual is not None and actual<=freeze['max_fpr']
        summary['hard_negative_share']=rate(sum(r['is_hard_negative'] for r in rows),len(rows))
        summary['held_out_scope']='C3/C4 only'
        summary['freeze_sha256']=digest(d/'freeze.json')
    args.out.mkdir(mode=0o700,parents=True,exist_ok=False)
    (args.out/'predictions.jsonl').write_text(''.join(json.dumps(r)+'\n' for r in rows))
    (args.out/'summary.json').write_text(json.dumps(summary,indent=2))
    print('Evaluated',len(rows),'unsupported',sum(unsupported.values()))
    if args.mode=='regression' and not all(r['matched'] for r in rows):
        raise SystemExit(1)

if __name__=='__main__':
    p=argparse.ArgumentParser()
    p.add_argument('--mode',choices=['development','regression','research'],required=True)
    for name in ('dataset','jar','out'):p.add_argument('--'+name,type=Path,required=True)
    for name in ('revision','rules'):p.add_argument('--'+name,required=True)
    p.add_argument('--case')
    args=p.parse_args()
    check(not args.case or args.mode=='development','partial evaluation disallowed')
    score(args)
