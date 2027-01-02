import unittest
import tempfile
from benchmark import *

class Tests(unittest.TestCase):
    def test_abstention(self):
        def row(label,v):
            return dict(ground_truth=label,verdict=v,is_hard_negative=label in BENIGN)
        r=metrics([row(SCAM,ALERT),row(SCAM,ABSTAIN),row(TRANSACTION,ALERT),row(UNKNOWN,ALERT)])
        self.assertEqual(r['recall'],rate(1,2))
        self.assertEqual(r['precision'],rate(1,2))
        self.assertEqual(r['hard_false_alarm'],rate(1,1))
        self.assertEqual(r['coverage'],rate(3,4))
        self.assertIsNone(metrics([])['precision']['rate'])
    def fixture(self):
        return [dict(split=s,collection_period='2026-0'+str(i),authenticity='authentic',
                     benchmark_eligible=True,review_status='approved',agreement_status='agreed',
                     consent_ref='approval',label_basis='two reviews',ground_truth=SCAM,is_hard_negative=False,
                     campaign_id=s,duplicate_group=s,translation_group=s,sender_group=s,domain_group=s,evidence=[])
                for i,s in enumerate(['development','validation','test'],1)]
    def test_disjoint(self):
        rows=self.fixture()
        authorize(rows)
        rows[-1]['evidence']=[{'sender_group':'development'}]
        with self.assertRaises(ValueError):authorize(rows)
    def test_unapproved_or_leaked(self):
        for field,value in [('review_status','pending'),('authenticity','synthetic'),
                            ('collection_period','2026-01'),('domain_group','unknown'),('translation_group','development')]:
            rows=self.fixture()
            rows[-1][field]=value
            with self.assertRaises(ValueError):authorize(rows)
    def test_duplicate(self):
        with tempfile.TemporaryDirectory() as tmp:
            p=Path(tmp)/'cases'
            p.write_text('{"case_id":"case"}\n'*2)
            with self.assertRaises(ValueError):read(p)

class DashboardTest(unittest.TestCase):
    def test_only_aggregate_cells(self):
        from dashboard import render
        sample=dict(mode='regression',evaluated=1,unsupported={},message='PRIVATE_VALUE',
                    breakdown=[dict(family='C1',language='Hindi',verdict=CAUTION,matched=True,count=1)])
        page=render(sample)
        self.assertNotIn('PRIVATE_VALUE',page)
        self.assertIn('default-src',page)
        for change in [dict(mode='research'),dict(evaluated=2),dict(breakdown=[])]:
            with self.assertRaises(ValueError):
                render({**sample,**change})
