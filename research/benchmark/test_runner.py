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
