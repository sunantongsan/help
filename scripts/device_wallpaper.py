"""Exercise the wallpaper flow by tapping the same controls as the user."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

package = 'com.sunantongsan.themestudio.launcher'
activity = package + '/com.sunantongsan.help.Home'
def adb(*args):
    return subprocess.check_output(['adb', *args], text=True).strip()

def find(label, tap=False, attempts=10):
    raw='No active accessibility window yet'
    for _ in range(attempts):
        try:
            adb('shell','uiautomator','dump','--compressed','/sdcard/wall-flow.xml')
            raw=adb('shell','cat','/sdcard/wall-flow.xml')
            root=ET.fromstring(raw)
        except (subprocess.CalledProcessError,ET.ParseError):
            time.sleep(.7)
            continue
        for node in root.iter('node'):
            values=[node.get(k,'').strip() for k in ('text','content-desc')]
            if not any(v.casefold()==label.casefold() or v.startswith(label+' · ') for v in values):
                continue
            x1,y1,x2,y2=map(int,re.findall(r'-?\d+',node.get('bounds','')))
            if x2<=x1 or y2<=y1: continue
            if tap: adb('shell','input','tap',str((x1+x2)//2),str((y1+y2)//2))
            return True
        time.sleep(.6)
    if attempts>2:
        photo('failure')
        print(adb('shell','dumpsys','wallpaper')[:2000])
        print(adb('logcat','-d','-s','BaanWallpaper:V','AndroidRuntime:E')[-3000:])
        print(raw[-15000:],flush=True)
        raise AssertionError('Missing visible control '+label)
    return False

def photo(name):
    Path('native-'+name+'.png').write_bytes(subprocess.check_output(['adb','exec-out','screencap','-p']))

def home_wall_ids():
    state=adb('shell','dumpsys','wallpaper')
    ids=re.findall(r'(?m)^\s*User 0:\s*id=(\d+)',state) or re.findall(r'\bmWallpaperId=(\d+)',state)
    if not ids: raise AssertionError(state[:10000])
    return ids

# A freshly provisioned device can leave HOME unassigned when a second launcher
# appears. Start the wallpaper checks on the system launcher as a configured phone would.
candidates=adb('shell','cmd','package','query-activities','--components','-a',
               'android.intent.action.MAIN','-c','android.intent.category.HOME').splitlines()
stock=next(line.strip() for line in candidates
           if '/' in line and line.strip().split('/')[0] in ('com.google.android.apps.nexuslauncher','com.android.launcher3'))
adb('shell','cmd','package','set-home-activity',stock)

adb('shell','am','force-stop',package)
adb('shell','am','start','-W','-n',activity)
find('เปิดธีมอนาคต',True)
find('สถานีอรุณ')
adb('shell','am','force-stop',package)
adb('shell','am','start','-W','-n',activity)
find('สถานีอรุณ')
find('ตัวช่วย',True)
find('สถานีอรุณ')
find('หน้าหลัก',True)
find('เปิดธีมย้อนยุค',True)
find('เรือนวันวาน')
find('ตั้งเป็นวอลเปเปอร์',True)
find('ยกเลิก',True)
before=home_wall_ids()
find('ตั้งเป็นวอลเปเปอร์',True)
find('หน้าจอหลัก',True)
find('ตั้งวอลเปเปอร์หน้าจอหลักแล้ว')
after=home_wall_ids()
assert before[0]!=after[0], (before,after)
find('ดูหน้าจอหลัก',True)
time.sleep(1)
photo('home-applied')
print('Confirmed wallpaper ID changed on launcher',before[0],after[0],flush=True)

adb('shell','am','start','-W','-n',activity)
if find('เลือกฉาก',attempts=1):find('เลือกฉาก',True)
find('ฉาก 3D',True)
find('ตั้งวอลเปเปอร์ 3D',True)
def world_is_active(state):
    return any('VillageWallpaper' in line and 'mWallpaperComponent' in line for line in state.splitlines())

# Picker variants offer either a single apply action or an additional destination sheet.
for step in range(7):
    state=adb('shell','dumpsys','wallpaper')
    if world_is_active(state):break
    for label in ('Home screen','Set wallpaper','Apply','Set as wallpaper','Home screen and lock screen'):
        if find(label,True,attempts=1):break
    time.sleep(.8)
else:
    print(adb('shell','cat','/sdcard/wall-flow.xml')[:16000],flush=True)
    raise AssertionError('No active 3D wallpaper on launcher: '+state[:6000])
adb('shell','input','keyevent','KEYCODE_HOME');time.sleep(2)
photo('home-3d')
print('Confirmed active 3D wallpaper on launcher',flush=True)

# Open the real themed home via the editor, then verify Android's HOME dispatch.
adb('shell','am','force-stop',package)
adb('shell','am','start','-W','-n',activity)
find('เลือกธีมต่อ',True)
find('เปิดธีมเกมเป็ดเป็ด',True)
find('ใช้ธีมหน้าหลัก',True)
find('กองบัญชาการเป็ด')
find('ใช้หน้าหลักนี้',True)
for attempt in range(15):
    focus=adb('shell','dumpsys','window')
    if any(('permissioncontroller' in line or 'RoleRequestActivity' in line) and 'mCurrentFocus=' in line
           for line in focus.splitlines()): break
    time.sleep(.3)
else: raise AssertionError('Android did not open its HOME role selector')
adb('shell','input','keyevent','KEYCODE_BACK')
find('ใช้หน้าหลักนี้')
adb('shell','cmd','package','set-home-activity',package+'/com.sunantongsan.help.ThemeHome')
find('ใช้หน้าหลักนี้',True)
find('เลือกธีม')
adb('shell','input','keyevent','KEYCODE_HOME')
find('กองบัญชาการเป็ด')
photo('duck-launcher')
find('ทุกแอป',True)
find('ปิด')
tree=ET.fromstring(adb('shell','cat','/sdcard/wall-flow.xml'))
drawer=next(node for node in tree.iter('node') if node.get('class')=='android.widget.ListView')
entry=next(node for node in drawer.iter('node') if node.get('text') and node.get('bounds'))
x1,y1,x2,y2=map(int,re.findall(r'-?\d+',entry.get('bounds')))
adb('shell','input','tap',str((x1+x2)//2),str((y1+y2)//2))
time.sleep(1)
adb('shell','input','keyevent','KEYCODE_HOME')
find('โทรศัพท์',True)
time.sleep(1)
focus=adb('shell','dumpsys','window','windows')
focused=[line for line in focus.splitlines() if 'mCurrentFocus=' in line and 'null' not in line]
if focused: assert package not in focused[0], focused[0]
adb('shell','input','keyevent','KEYCODE_HOME')
find('เลือกธีม',True)
find('เปิดธีมอนาคต',True)
find('ใช้ธีมหน้าหลัก',True)
find('ใช้หน้าหลักนี้',True)
find('สถานีอรุณ')
find('เลือกธีม')
photo('space-launcher')
print('Confirmed theme preview, cancellation, HOME dispatch, app drawer and theme switch',flush=True)
