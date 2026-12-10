"""Exercise the wallpaper flow by tapping the same controls as the user."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

package = 'com.sunantongsan.themestudio.wallpaper'
activity = package + '/com.sunantongsan.help.Home'
def adb(*args):
    return subprocess.check_output(['adb', *args], text=True).strip()

def find(label, tap=False, attempts=10):
    for _ in range(attempts):
        adb('shell','uiautomator','dump','--compressed','/sdcard/wall-flow.xml')
        raw = adb('shell','cat','/sdcard/wall-flow.xml')
        for node in ET.fromstring(raw).iter('node'):
            values=[node.get(k,'').strip() for k in ('text','content-desc')]
            if not any(v.casefold()==label.casefold() or v.startswith(label+' · ') for v in values):
                continue
            x1,y1,x2,y2=map(int,re.findall(r'-?\d+',node.get('bounds','')))
            if x2<=x1 or y2<=y1: continue
            if tap: adb('shell','input','tap',str((x1+x2)//2),str((y1+y2)//2))
            return True
        time.sleep(.6)
    if attempts>2:
        print(raw[-15000:],flush=True)
        raise AssertionError('Missing visible control '+label)
    return False

def photo(name):
    Path('native-'+name+'.png').write_bytes(subprocess.check_output(['adb','exec-out','screencap','-p']))

def home_wall_ids():
    state=adb('shell','dumpsys','wallpaper')
    ids=re.findall(r'\bmWallpaperId=(\d+)',state)
    if not ids: raise AssertionError(state[:10000])
    return ids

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
find('Set wallpaper',True)
# Device-dependent confirmation sheet.
if find('Home screen',attempts=2):find('Home screen',True)
elif find('Home screen and lock screen',attempts=1):find('Home screen and lock screen',True)
for _ in range(10):
    state=adb('shell','dumpsys','wallpaper')
    if any('VillageWallpaper' in line and ('mWallpaperComponent' in line or 'mName=' in line) for line in state.splitlines()): break
    time.sleep(1)
else: raise AssertionError('No active 3D wallpaper on launcher: '+state[:6000])
adb('shell','input','keyevent','KEYCODE_HOME');time.sleep(2)
photo('home-3d')
print('Confirmed active 3D wallpaper on launcher',flush=True)
