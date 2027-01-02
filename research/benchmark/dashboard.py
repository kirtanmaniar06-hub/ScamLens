"""Render an offline, aggregate-only dashboard for synthetic regressions."""
import json
import sys
from pathlib import Path
from benchmark import VERDICTS

FAMILIES = ['Sender identity','Destination control','Payment direction','Recurring mandate',
            'Impossible process','Disguised attachment']
LANGUAGES = ['English','Hindi','Hinglish']


def render(summary):
    if summary['mode'] != 'regression':
        raise ValueError('Only synthetic regression summaries are supported')
    data = []
    for row in summary['breakdown']:
        family = ['C'+str(i) for i in range(1,7)].index(row['family'])
        language = LANGUAGES.index(row['language'])
        verdict = list(VERDICTS.values()).index(row['verdict'])
        n = row['count']
        if type(n) is not int or n <= 0 or type(row['matched']) is not bool:
            raise ValueError('Invalid aggregate')
        data.append([family,language,verdict,int(row['matched']),n])
    if not data or sum(d[-1] for d in data) != summary['evaluated']:
        raise ValueError('Inconsistent total')
    unsupported = sum(summary['unsupported'].values())
    if type(unsupported) is not int or unsupported < 0:
        raise ValueError('Invalid unsupported count')
    # Only numeric cells and fixed labels reach the page.
    return PAGE.replace('@@DATA@@',json.dumps([data,FAMILIES,LANGUAGES,list(VERDICTS.values()),unsupported]))


PAGE = """<!doctype html>
<html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'; script-src 'unsafe-inline'">
<title>ScamLens · Regression dashboard</title>
<style>
*{box-sizing:border-box}body{margin:0;background:#f2f5f8;color:#142842;font:15px/1.5 system-ui,sans-serif;font-variant-numeric:tabular-nums}
main{max-width:1120px;margin:auto;padding:32px 24px}header,.line,.filters,.stat{display:flex;justify-content:space-between;align-items:center;gap:12px}
header{font-weight:750;font-size:19px}header span{font-size:11px;text-transform:uppercase;letter-spacing:1.3px;color:#29625b;background:#d7f1ea;border-radius:30px;padding:7px 14px}
h1{font-size:clamp(29px,4vw,42px);letter-spacing:-1.4px;line-height:1.16;margin:32px 0 8px}
p{color:#516479;margin:6px 0 16px}select,button{font:inherit;background:white;border:1px solid #cbd6df;border-radius:8px;color:inherit;padding:8px 12px;cursor:pointer}
.filters{justify-content:flex-start;flex-wrap:wrap;margin:24px 0}.filters label{font-weight:600;font-size:13px}select{margin-left:8px}
.cards,.charts{display:grid;grid-template-columns:repeat(3,1fr);gap:16px;margin:16px 0}.charts{grid-template-columns:1.25fr 1fr}
article{background:white;padding:22px;border:1px solid #dee6ed;border-radius:16px}
.cards article:first-child{background:#122e47;color:white}strong{display:block;font-size:34px;letter-spacing:-1px}small{font-size:13px;color:#56687c}
h2{font-size:18px;margin:0 0 5px;letter-spacing:-.45px}.row{margin-top:14px}.bar{height:8px;background:#eaf0f4;border-radius:7px;margin:6px 0;overflow:hidden}.bar i{display:block;height:100%;border-radius:7px}
.line span{font-size:14px}.line b{white-space:nowrap}.line em{font-style:normal;color:#59728c;font-weight:700;margin-right:9px}
footer{padding:12px 2px;color:#53677c;font-size:13px}.stat{flex-wrap:wrap}.stat b{font-size:14px}
@media(max-width:720px){.charts,.cards{grid-template-columns:1fr}.cards article{display:flex;justify-content:space-between;align-items:center;padding:12px 16px}strong{font-size:24px}main{padding:20px 14px}article{padding:16px}.filters{align-items:stretch;flex-direction:column}select{max-width:70%}header span{font-size:10px}}
</style>
<main><header>◈ ScamLens <span>Synthetic regression</span></header>
<h1>Rule coverage &amp; verdicts</h1>
<p>Each match checks the expected verdict and supplied rule IDs. Translations count as separate cases.</p>
<div class="filters"><label>Rule <select id="rule"></select></label><label>Language <select id="lang"></select></label><button id="reset">Reset filters</button></div>
<section aria-live="polite"><div class="cards"><article>Matched<strong id="matched"></strong></article><article>Mismatches<strong id="missed"></strong></article><article>Evaluated<strong id="total"></strong></article></div>
<div class="charts"><article><h2>Matches by rule</h2><small>Matched / evaluated</small><div id="families"></div></article>
<article><h2>Verdict distribution</h2><small>Count and share of selected cases</small><div id="verdicts"></div></article></div>
<article><h2>Language checks</h2><div class="stat" id="languages"></div></article></section>
<footer><b id="unsupported"></b> Registry, destination ownership and file inspection are simulated. The examples informed rule development. These figures do not estimate real-world accuracy.</footer></main>
<script>
const [data,names,languages,verdicts,unsupported]=@@DATA@@;
const el=id=>document.getElementById(id), rule=el('rule'), lang=el('lang');
function options(menu,items,title){menu.add(new Option(title,-1));items.forEach((v,i)=>menu.add(new Option(v,i)));menu.onchange=draw}
options(rule,names.map((v,i)=>'C'+(i+1)+' · '+v),'All rules');options(lang,languages,'All languages');
el('reset').onclick=()=>{rule.value=lang.value=-1;draw()};
const sum=rows=>rows.reduce((n,r)=>n+r[4],0), matches=rows=>sum(rows.filter(r=>r[3]));
function bar(title,value,n,d,color){return '<div class="row"><div class="line"><span>'+title+'</span><b>'+value+'</b></div><div class="bar"><i style="background:'+color+';width:'+(d?100*n/d:0)+'%"></i></div></div>'}
function draw(){
 const rows=data.filter(r=>(+rule.value<0||r[0]===+rule.value)&&(+lang.value<0||r[1]===+lang.value));
 const n=sum(rows),m=matches(rows);
 el('matched').textContent=m+' / '+n;el('missed').textContent=n-m;el('total').textContent=n;
 el('families').innerHTML=names.map((v,i)=>{let a=rows.filter(r=>r[0]===i);return a.length?bar('<em>C'+(i+1)+'</em>'+v,matches(a)+' / '+sum(a),matches(a),sum(a),'#087d78'):''}).join('')||'No cases';
 el('verdicts').innerHTML=verdicts.map((v,i)=>{let x=sum(rows.filter(r=>r[2]===i));return bar(v,x+' · '+(n?(100*x/n).toFixed(1)+'%':'—'),x,n,['#cb4d47','#ce851c','#167a89','#627697'][i])}).join('');
 el('languages').innerHTML=languages.map((v,i)=>{let a=rows.filter(r=>r[1]===i);return a.length?'<b>'+v+' &nbsp; '+matches(a)+' / '+sum(a)+'</b>':''}).join('');
 el('unsupported').textContent='Unsupported across the full run — '+unsupported+'.';
}
draw();
</script></html>"""

if __name__ == '__main__':
    output=render(json.loads(Path(sys.argv[1]).read_text()))
    with Path(sys.argv[2]).open('x',encoding='utf-8') as f:
        f.write(output)
