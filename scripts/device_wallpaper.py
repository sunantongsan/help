"""Exercise the wallpaper flow by tapping the same controls as the user."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

package = 'com.sunantongsan.themestudio.homes'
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

def studio():
    adb('shell','am','start','-W','-n',package+'/com.sunantongsan.help.PackStudio')

def wait_for_pin():
    for _ in range(10):
        adb('shell','uiautomator','dump','--compressed','/sdcard/pin.xml')
        tree=ET.fromstring(adb('shell','cat','/sdcard/pin.xml'))
        for node in tree.iter('node'):
            title=node.get('text','').strip().lower()
            if node.get('clickable')!='true' or title not in ('add to home screen','add automatically','add','create'):
                continue
            x,y,r,b=map(int,re.findall(r'-?\d+',node.get('bounds')))
            adb('shell','input','tap',str((x+r)//2),str((y+b)//2));return
        time.sleep(.4)
    raise AssertionError(ET.tostring(tree,encoding='unicode'))

homes=adb('shell','cmd','package','query-activities','--components','-a','android.intent.action.MAIN','-c','android.intent.category.HOME')
assert package+'/com.sunantongsan.help.ThemeHome' in homes
system_home=next(line.strip() for line in homes.splitlines() if '/' in line and package not in line)
adb('shell','cmd','package','set-home-activity',system_home)
adb('shell','wm','size','420x900')
studio()
find('คืนหน้าหลักเดิม')
for name in ('อดีต','อนาคต','เป็ดเป็ด','วิว','ดอกไม้','การ์ตูน'):
    find('เปิดชุด'+name)
photo('collection-gallery')
find('เปิดชุดเป็ดเป็ด',True)
find('วิดเจ็ต')
photo('pack-studio')
find('คืนหน้าหลักเดิม',True)
time.sleep(.7)
focus=adb('shell','dumpsys','window')
assert any('mCurrentFocus=' in line and ('settings' in line.lower() or 'permissioncontroller' in line.lower()) for line in focus.splitlines())
adb('shell','input','keyevent','KEYCODE_BACK')
find('เพิ่มนาฬิกา',True)
wait_for_pin()
time.sleep(1)
adb('shell','input','keyevent','KEYCODE_HOME')
time.sleep(1)
photo('pack-clock')
assert 'PackWidget$Clock3' in adb('shell','dumpsys','appwidget')
studio()
if find('เปิดชุดเป็ดเป็ด',attempts=2): find('เปิดชุดเป็ดเป็ด',True)
find('พื้นหลัง',True)
find('ตั้งวอลเปเปอร์ชุดนี้',True)
find('ยกเลิก',True)
before=home_wall_ids()
find('ตั้งวอลเปเปอร์ชุดนี้',True)
find('ตั้งพื้นหลัง',True)
for _ in range(12):
    if home_wall_ids()[0]!=before[0]: break
    time.sleep(.4)
else: raise AssertionError('Pack wallpaper did not apply')
find('ไอคอน',True)
photo('collection-icons')
for _ in range(4):
    if find('เลือกไอคอนโทรศัพท์',attempts=1): break
    adb('shell','input','swipe','150','500','150','180','400')
    if find('คลังภาพเดิมและตัวช่วย',attempts=1): break
find('เลือกไอคอนโทรศัพท์',True)
find('ใช้ไอคอนนี้เปิดแอปใด')
find('Camera',True)
wait_for_pin()
time.sleep(.8)
assert 'kit.3.0.' in adb('shell','dumpsys','shortcut')
adb('shell','input','keyevent','KEYCODE_HOME')
time.sleep(.7)
photo('pack-on-system-home')
print('Verified system HOME settings, clock pin, app shortcut and pack wallpaper',flush=True)
adb('shell','wm','size','reset')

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

adb('shell','am','force-stop',package)
adb('shell','am','start','-W','-n',activity)
find('เลือกฉาก',True)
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

# Exercise the installed HOME activity, navigation, app drawer and all six local artwork sets.
adb('shell','cmd','package','set-home-activity',package+'/com.sunantongsan.help.ThemeHome')
adb('shell','input','keyevent','KEYCODE_HOME')
find('แอปทั้งหมด',True)
find('เลือกธีม · บ้านธีม',True)
for name in ('อดีต','อนาคต','เป็ดเป็ด','วิว','ดอกไม้','การ์ตูน'):
    find('เปิดชุด'+name,True)
    find('ใช้ธีมทั้งหน้าหลัก',True)
    find('แอปทั้งหมด')
    photo('approved-'+str(('อดีต','อนาคต','เป็ดเป็ด','วิว','ดอกไม้','การ์ตูน').index(name)))
    find('แอปทั้งหมด',True)
    find('เลือกธีม · บ้านธีม',True)
adb('shell','cmd','package','set-home-activity',system_home)
