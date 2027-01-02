import unittest
from audit import *

class Check(unittest.TestCase):
    def setUp(self):
        self.m=ET.parse('app/src/main/AndroidManifest.xml').getroot()
        # Fixtures represent merged XML. Removal markers only exist in source.
        for parent in (self.m, self.m.find('application')):
            for node in list(parent):
                if node.get('{http://schemas.android.com/tools}node') == 'remove':
                    parent.remove(node)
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

    def test_debug_scope(self):
        for dep in self.p['debug_dependencies']:
            with self.subTest(dep=dep):
                self.d=[dep]
                self.assertTrue(self.check())
                self.assertFalse(inspect(self.m,self.b,self.d,self.p,'debug'))

    def test_backup_rejects_include_and_missing_domains(self):
        for tag in ('cloud-backup','device-transfer'):
            rules=self.b.find(tag)
            extra=ET.SubElement(rules,'include',{'domain':'database','path':'.'})
            self.assertTrue(self.check())
            rules.remove(extra)
            original=rules[0]
            rules.remove(original)
            self.assertTrue(self.check())
            rules.append(original)
            self.assertFalse(self.check())

    def test_backup_flag(self):
        self.m.find('application').set(ANDROID+'allowBackup','true')
        self.assertIn('backup configuration',self.check())

    def test_parser_isolation(self):
        parser=next(n for n in self.m.findall('application/service')
                    if n.get(ANDROID+'name','').endswith('.ParserService'))
        parser.set(ANDROID+'isolatedProcess','false')
        self.assertIn('parser isolation',self.check())

    def test_guard_required(self):
        for name,guard in self.p['exports'].items():
            if guard:
                app=self.m.find('application')
                node=ET.SubElement(app,'service',{ANDROID+'name':name,ANDROID+'exported':'true',
                                                 ANDROID+'permission':guard})
                self.assertFalse(self.check())
                node.attrib.pop(ANDROID+'permission')
                self.assertIn('unapproved export or changed guard', self.check())
                app.remove(node)

    def test_internet_denied(self):
        ET.SubElement(self.m,'uses-permission',{ANDROID+'name':'android.permission.INTERNET'})
        self.assertIn('unapproved permission',self.check())

    def test_cli_rejects_unapproved_inputs(self):
        import tempfile
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp)
            def git(*args):
                subprocess.run(['git',*args],cwd=root,check=True,stdout=subprocess.DEVNULL)
            git('init','-q')
            git('-c','user.name=Fixture','-c','user.email=test@example.invalid',
                'commit','--allow-empty','-qm','fixture')
            backup=root/'app/src/main/res/xml/private_data.xml'
            backup.parent.mkdir(parents=True)
            ET.ElementTree(self.b).write(backup)
            build=root/'app/build'
            (build/'privacy').mkdir(parents=True)
            for variant in ('debug','release'):
                manifest=build/'intermediates/merged_manifests'/variant/'AndroidManifest.xml'
                manifest.parent.mkdir(parents=True)
                ET.ElementTree(self.m).write(manifest)
                deps=build/'privacy'/(variant+'.txt')
                deps.write_text('androidx.work:work-runtime:2.10.0\n')
            def verify(code, message):
                run=subprocess.run([sys.executable,'-B',str(Path(__file__).resolve().with_name('audit.py')),
                                    'HEAD'],cwd=root,capture_output=True,text=True)
                self.assertEqual(run.returncode,code,run.stderr+run.stdout)
                self.assertIn(message,run.stdout)
            verify(0,'')
            deps.write_text('fixture:analytics:1\n')
            verify(1,'release unapproved analytics')
            deps.write_text('androidx.work:work-runtime:2.10.0\n')
            ET.SubElement(self.m,'uses-permission',{ANDROID+'name':'android.permission.READ_SMS'})
            ET.ElementTree(self.m).write(manifest)
            verify(1,'release unapproved permission')

    def test_debug_exports(self):
        for name in self.p['debug_exports']:
            ET.SubElement(self.m.find('application'),'activity',
                          {ANDROID+'name':name,ANDROID+'exported':'true'})
            self.assertIn('unapproved export or changed guard',self.check())
            self.assertFalse(inspect(self.m,self.b,self.d,self.p,'debug'))

    def test_foreground_service_denied(self):
        ET.SubElement(self.m,'uses-permission',{ANDROID+'name':'android.permission.FOREGROUND_SERVICE'})
        self.assertIn('unapproved permission',self.check())
