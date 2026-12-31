import unittest
from audit import *

class Check(unittest.TestCase):
    def setUp(self):
        self.m=ET.parse('app/src/main/AndroidManifest.xml').getroot()
        self.b=ET.parse('app/src/main/res/xml/private_data.xml').getroot()
        self.p=json.loads(Path(__file__).with_name('policy.json').read_text())
        self.p['dependencies']=['fixture:core:1']
        self.d=['fixture:core:1']
    def check(self):
        return inspect(self.m,self.b,self.d,self.p)
    def test_baseline(self):
        self.assertFalse(self.check())
    def test_permission(self):
        ET.SubElement(self.m,'uses-permission-sdk-23',{ANDROID+'name':'android.permission.READ_SMS'})
        self.assertIn('unapproved permission',self.check())
    def test_backup(self):
        self.b.remove(self.b.find('device-transfer'))
        self.assertTrue(self.check())
    def test_export(self):
        ET.SubElement(self.m.find('application'),'receiver',{ANDROID+'exported':'true'})
        self.assertTrue(self.check())
    def test_dependency(self):
        for item in ['fixture:lib:1','fixture:analytics:1','fixture:okhttp:1']:
            self.d=[item]
            self.assertTrue(self.check())
        self.d=[]
        self.assertTrue(self.check())
    def test_secret(self):
        self.assertTrue(SECRET.search(b'ghp_'+b'X'*36))
    def test_service(self):
        svc=ET.SubElement(self.m.find('application'),'service',{ANDROID+'exported':'false'})
        ET.SubElement(ET.SubElement(svc,'intent-filter'),'action',{ANDROID+'name':next(iter(GUARDS))})
        self.assertIn('sensitive service',self.check())
