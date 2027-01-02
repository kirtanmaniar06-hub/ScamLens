import json
import os
import unittest
import tempfile
from pathlib import Path
from argparse import Namespace
from benchmark import score, ALERT, ABSTAIN

class RunnerTest(unittest.TestCase):
    def test_blinded_and_unrelated(self):
        jar=Path(os.environ.get('SCAMLENS_RUNNER','build/bench/runner.jar')).resolve()
        if not jar.is_file():
            self.skipTest('Build runner.jar first')
        with tempfile.TemporaryDirectory() as tmp:
            d=Path(tmp)
            cases=[]
            inputs=[]
            for i in range(3):
                cases.append(dict(case_id=str(i),primary_family='C3',language='English',
                    evidence=[],expected_verdict=ALERT if i==0 else ABSTAIN,authenticity='synthetic'))
                inputs.append(dict(case_id=str(i),language='English',message='Scan to receive a refund',
                    observation={'uri_defanged':'upi[:]//pay?pa=fixture@invalid&am=10&cu=INR'},
                    pair_basis='unrelated' if i==2 else 'scenario'))
            for name,rows in [('inputs',inputs),('cases',cases)]:
                (d/(name+'.jsonl')).write_text(''.join(json.dumps(r)+'\n' for r in rows))
            args=Namespace(dataset=d,jar=jar,mode='development',case=None,out=d/'run',rules='test',revision='test')
            score(args)
            preds=[json.loads(line) for line in (args.out/'predictions.jsonl').read_text().splitlines()]
            self.assertEqual([ALERT,ALERT,ABSTAIN],[p['verdict'] for p in preds])
            args.mode='research'
            with self.assertRaises(ValueError):score(args)

    def test_context_is_not_a_label_and_missing_observations_are_withheld(self):
        jar=Path(os.environ.get('SCAMLENS_RUNNER','build/bench/runner.jar')).resolve()
        if not jar.is_file():
            self.skipTest('Build runner.jar first')
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp)
            cases=[]
            inputs=[]
            for i,(text,basis,v,rules) in enumerate([
                ('Invoice PDF','scenario',ALERT,['C6']),
                ('Invoice PDF','missing',ABSTAIN,[]),
                ('Here is an APK','scenario',ABSTAIN,[]),
                ('Never share your OTP','scenario',ABSTAIN,[]),
                ('Tell me your OTP','scenario',ALERT,['C5']),
            ]):
                cases.append(dict(case_id=str(i),primary_family='C6' if i<3 else 'C5',
                    language='English',evidence=[],expected_verdict=v,expected_rule_ids=rules,
                    authenticity='synthetic'))
                inputs.append(dict(case_id=str(i),language='English',message=text,pair_basis=basis,
                    observation={'context':'prevention','filename':'file.pdf','simulated_static_result':'APK'}))
            for name,rows in [('inputs',inputs),('cases',cases)]:
                (root/(name+'.jsonl')).write_text(''.join(json.dumps(r)+'\n' for r in rows))
            args=Namespace(dataset=root,jar=jar,mode='regression',case=None,out=root/'run',rules='test',revision='test')
            score(args)
            self.assertEqual(json.loads((args.out/'summary.json').read_text())['overall']['n'],5)
