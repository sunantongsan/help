"""Bake the Thai village miniatures. 16-byte vertices are shared by GLES and WebGL."""
from pathlib import Path
import gzip, math, random, struct
root=Path(__file__).resolve().parents[1]/"app/src/main/assets/world"
root.mkdir(exist_ok=True)
verts=bytearray()
motion=0
pivot=(0,0,0)
def group(m=0,p=(0,0,0)):
    global motion,pivot
    motion,pivot=m,p
def tri(a,b,c,col):
    u=[b[i]-a[i] for i in range(3)];v=[c[i]-a[i] for i in range(3)]
    n=[u[1]*v[2]-u[2]*v[1],u[2]*v[0]-u[0]*v[2],u[0]*v[1]-u[1]*v[0]]
    length=math.sqrt(sum(i*i for i in n)) or 1
    light=.76+.24*sum(n[i]*(-.48,.83,.28)[i] for i in range(3))/length
    rgb=[min(255,int(int(col[i:i+2],16)*light)) for i in (0,2,4)]
    for p in (a,b,c):
        verts.extend(struct.pack('<6h4B',*[round(x*64) for x in (*p,*pivot)],*rgb,motion))
def quad(a,b,c,d,col):tri(a,b,c,col);tri(a,c,d,col)
def box(x,y,z,w,h,d,col):
    a,b=x-w/2,x+w/2;j,k=y-h/2,y+h/2;s,t=z-d/2,z+d/2
    p=[(a,j,s),(b,j,s),(b,k,s),(a,k,s),(a,j,t),(b,j,t),(b,k,t),(a,k,t)]
    for ids in [(4,5,6,7),(1,0,3,2),(0,4,7,3),(5,1,2,6),(3,7,6,2),(0,1,5,4)]:quad(*(p[i] for i in ids),col)
def oval(x,y,z,w,h,d,col,steps=10,rings=6):
    def pt(i,j):
        a=math.pi*2*i/steps;b=math.pi*(j/rings-.5)
        return (x+w*math.cos(a)*math.cos(b),y+h*math.sin(b),z+d*math.sin(a)*math.cos(b))
    for j in range(rings):
        for i in range(steps):
            a,b,c,e=pt(i,j),pt(i,j+1),pt(i+1,j+1),pt(i+1,j)
            if j<rings-1:tri(a,b,c,col)
            if j:tri(a,c,e,col)
def tube(a,b,r1,r2,col,sides=8):
    axis=[b[i]-a[i] for i in range(3)];l=math.sqrt(sum(x*x for x in axis)) or 1
    n=[x/l for x in axis]
    def cross(u,v):return [u[1]*v[2]-u[2]*v[1],u[2]*v[0]-u[0]*v[2],u[0]*v[1]-u[1]*v[0]]
    u=cross(n,(0,1,0) if abs(n[1])<.9 else (1,0,0));l=math.sqrt(sum(x*x for x in u));u=[x/l for x in u];v=cross(n,u)
    def pt(t,r,i):return tuple(t[j]+r*(u[j]*math.cos(2*math.pi*i/sides)+v[j]*math.sin(2*math.pi*i/sides)) for j in range(3))
    for i in range(sides):
        m,o=pt(a,r1,i),pt(a,r1,i+1);p,q=pt(b,r2,i),pt(b,r2,i+1)
        quad(m,o,q,p,col);tri(a,o,m,col);tri(b,p,q,col)
def tree(x,z,size=1):
    tube((x,0,z),(x+.16*size,2.25*size,z),.14*size,.085*size,'806141')
    for dx,dy,dz,c in [(-.47,2.18,.06,'839453'),(.41,2.24,-.12,'63814f'),(0,2.67,0,'a0aa60')]:
        oval(x+dx*size,dy*size,z+dz*size,.83*size,.68*size,.80*size,c,7,4)
def hut(x,z,s=1):
    for dx in (-.68,.68):
        for dz in (-.5,.5):box(x+dx*s,.42*s,z+dz*s,.12*s,.84*s,.12*s,'78522f')
    box(x,.98*s,z,1.55*s,.82*s,1.18*s,'b58953')
    for dx in (-.4,.38):box(x+dx*s,1.02*s,z+.601*s,.33*s,.4*s,.04*s,'454938')
    a=(x-.94*s,1.34*s,z-.8*s);b=(x+.94*s,1.34*s,z-.8*s);c=(x+.94*s,1.34*s,z+.8*s);d=(x-.94*s,1.34*s,z+.8*s)
    e=(x-.94*s,2.04*s,z);f=(x+.94*s,2.04*s,z)
    quad(a,e,f,b,'9e543c');quad(d,c,f,e,'b56844');tri(a,d,e,'91663c');tri(b,f,c,'91663c')
def ground(col):
    box(0,-.17,0,64,.28,50,col)
    for i in range(13):
        x=-24+i*4
        oval(x,.8,-12+(i%3)*.7,4.8,2.4+(i%4)*.5,3.5,['91aa8b','a4b297','99ac8c'][i%3],8,4)
    for x,z,s in [(-6,-4,1.4),(-3,-6,1.1),(1,-7,1.5),(5,-5,1.45),(7,-3,1.1)]:tree(x,z,s)
def human(x,z,s,shirt,m=0,bend=0,y=0,hat=False):
    group(m,(x,y,z))
    for side in (-1,1):
        tube((x+.12*s*side,y+.08*s,z),(x+.10*s*side,y+.57*s,z),.075*s,.085*s,'4e5052')
    hip=(x,y+.54*s,z);neck=(x+bend*s,y+(.99-abs(bend)*.35)*s,z)
    tube(hip,neck,.16*s,.22*s,shirt)
    for side in (-1,1):
        tube((neck[0],neck[1]-.06*s,z+.16*s*side),(neck[0]+(.07+bend*.4)*s,y+(.54-abs(bend)*.23)*s,z+.20*s*side),.063*s,.046*s,'b88056')
    yy=neck[1]+.16*s;oval(neck[0],yy,z,.145*s,.175*s,.15*s,'c38c60',8,5)
    if hat:tube((neck[0],yy+.1*s,z),(neck[0],yy+.29*s,z),.32*s,.025*s,'dcc380',12)
    else:oval(neck[0],yy+.10*s,z,.15*s,.10*s,.155*s,'42382e',8,4)
    group()
def buffalo(x,y,z,s):
    oval(x,y+.57*s,z,.60*s,.33*s,.29*s,'67645b')
    oval(x-.49*s,y+.71*s,z,.255*s,.27*s,.25*s,'706d61')
    for dx in (-.36,.35):
        for dz in (-.19,.19):tube((x+dx*s,y,z+dz*s),(x+dx*s,y+.50*s,z+dz*s),.065*s,.089*s,'58574e')
    for side in (-1,1):
        tube((x-.48*s,y+.84*s,z+.15*s*side),(x-.41*s,y+1.08*s,z+.43*s*side),.083*s,.015*s,'d9cba4')
    oval(x-.68*s,y+.62*s,z,.15*s,.12*s,.19*s,'57564e')
def bus():
    ground('a9ae74');box(0,.004,0,52,.065,4.25,'d9a576');hut(-3.8,-3.7,1.35);hut(2.4,-3.7,1.5)
    rng=random.Random(1974)
    for _ in range(86):
        x,z=rng.uniform(-9,9),rng.uniform(-2.08,2.08)
        oval(x,.044,z,rng.uniform(.03,.11),.011,rng.uniform(.02,.06),rng.choice(['c49b76','ddb68b','d4ad81']),5,2)
    for x in (-6,-3,0,3,6):
        box(x,.42,-2.52,.12,.85,.12,'866e4b')
        box(x+1.45,.67,-2.52,2.94,.09,.07,'b59362')
    for x in (-3.6,3.65):
        tube((x,0,-2.07),(x,3.15,-2.07),.09,.065,'90714f')
        box(x,2.97,-2.07,.91,.09,.09,'795b47')
    for side in (-.31,.31):
        tube((-3.6+side,3,-2.07),(side,2.76,-2.07),.014,.014,'584d41')
        tube((side,2.76,-2.07),(3.65+side,3,-2.07),.014,.014,'584d41')
    group(1)
    oval(0,.06,0,2.12,.021,.81,'a18060',18,3)
    box(.22,.57,0,3.5,.46,1.10,'ac4534');box(.50,.90,0,2.85,.36,1.12,'f3ce93')
    box(-1.52,.64,0,1.04,.51,.91,'b04735');box(-1.52,.93,0,.99,.12,.91,'efd19e')
    box(.48,1.41,0,2.85,.8,.98,'435550');box(.48,1.85,0,3.05,.14,1.25,'b34b34')
    box(.48,1.75,0,2.97,.13,1.17,'f5cc90')
    # Rounded roof crown, luggage deck, strapped cases and painted side rails.
    oval(.48,1.88,0,1.49,.13,.595,'bc6246',20,6)
    box(.65,2.006,0,1.9,.055,.79,'ba9269')
    for side in (-1,1):
        for xx in (-.30,.14,.58,1.04,1.59):box(xx,2.09,.39*side,.029,.18,.029,'88765a')
        tube((-.36,2.17,.39*side),(1.64,2.17,.39*side),.024,.024,'c4aa7e')
    for xx,zz,w,h,d,col in [(-.08,-.05,.40,.26,.49,'806747'),(.43,.02,.43,.29,.53,'a78755'),(1.12,-.05,.63,.28,.41,'76806a')]:
        box(xx,2.05+h/2,zz,w,h,d,col)
        for off in (-.26,.26):box(xx+w*off,2.06+h/2,zz,.028,h+.024,d+.018,'695740')
    for side in (-1,1):
        z=.526*side
        for i in range(6):
            x=-.65+i*.45;box(x,1.42,z,.37,.48,.05,'91a89a')
            oval(x,1.37,z+.028*side,.073,.096,.035,'ac7653',7,4)
            box(x-.22,1.42,z,.045,.64,.075,'d4b17b')
        box(.42,.77,.567*side,3,.065,.045,'e6b45b')
        box(.42,.96,.575*side,3,.045,.045,'a14934')
        for xx in (-.81,-.41,-.01,.39,.79,1.19,1.59):
            box(xx,.91,.577*side,.017,.27,.025,'b58a62')
        box(-1.5,.90,.477*side,.94,.042,.05,'d9b466')
        for xx in (-1.78,-1.70,-1.62,-1.54):
            box(xx,.77,.468*side,.032,.13,.018,'654d41')
        tube((-1.02,1.22,.56*side),(-1.17,1.40,.73*side),.022,.022,'a89477')
        oval(-1.18,1.42,.73*side,.07,.10,.035,'4b5149')
        for xw in (-1.44,1.37):
            for k in range(8):
                a=k*math.pi/8;b=(k+1)*math.pi/8
                tube((xw+.375*math.cos(a),.39+.375*math.sin(a),.665*side),(xw+.375*math.cos(b),.39+.375*math.sin(b),.665*side),.043,.043,'994934')
    box(-.96,1.47,0,.06,.42,.88,'a8b6a0');box(-1.009,1.46,0,.045,.47,.04,'714a37')
    box(-2.05,.62,0,.06,.36,.59,'4c4c45')
    for k in range(5):box(-2.092,.50+k*.065,0,.04,.020,.54,'e9cba0')
    for side in (-1,1):oval(-2.035,.72,.377*side,.06,.08,.08,'ffe4a0')
    box(-2.08,.36,0,.14,.09,1.03,'bcb8a7')
    for x in (-1.44,1.37):
        for side in (-1,1):
            z=.56*side;group(2,(x,.39,z))
            tube((x,.39,z-.13),(x,.39,z+.13),.34,.34,'343a36',16)
            edge=z+side*.14
            tube((x,.39,edge),(x,.39,edge+.03*side),.19,.19,'c3ae8b',12)
            for i in range(4):
                a=i*math.pi/2;oval(x+.10*math.cos(a),.39+.1*math.sin(a),edge+.04*side,.028,.028,.025,'625c50',6,3)
    for i in range(7):
        x=2.1+i*.31;z=-.2+.11*(i%3);group(3,(x,.3,z));oval(x,.21+i*.075,z,.33,.15+i*.018,.27,'dfb48a',7,4)
    group()
def rice():
    ground('91a468')
    for n in range(4):
        box(0,.012,n*1.9-3,18,.07,1.72,'a4c0a2');box(0,.084,n*1.9-3.9,18,.14,.19,'8d9256')
    for i in range(-11,12):
        for j in range(-6,6):
            x,z=i*.36+(j%2)*.14,j*.43
            for lean in (-.08,.08):tri((x-.025,.06,z),(x+.023,.06,z+.01),(x+lean,.29,z-.03),'64854b')
    for x,z,c in [(-1.4,.65,'947399'),(.12,.31,'6c8d87'),(1.15,-.78,'a96752')]:human(x,z,.92,c,4,.39,.04,True)
    buffalo(-.5,.12,-2.55,1.02);human(-.40,-2.55,.64,'be854e',0,0,.70)
    hut(3.6,-5,.92)
def yard():
    ground('c3a679');tree(-2.9,-1,1.56);hut(1.65,-3.3,1.65);box(-1.66,.42,.45,1.7,.12,.85,'a47b47')
    for dx in (-.68,.68):box(-1.66+dx,.20,.42,.13,.40,.68,'806039')
    for i in range(5):oval(-2.21+i*.28,.51,.48,.13,.071,.12,['a7a958','dcae62','89a060'][i%3])
    human(-1.6,-.27,.76,'d9a259');human(-2.35,1.03,.73,'80a5a0')
    human(-.43,.3,.89,'9b7582');human(1.91,.32,.93,'81a295');human(.79,.30,.91,'d59e60',5)
    tube((-.42,.53,.32),(1.91,.53,.34),.019,.019,'b34f47',6)
def companion(idx):
    # Small sculpted animals look towards the camera beside the bottom-right road edge.
    x,y,z=1.64,.05,1.39
    if idx==2:buffalo(x,y,z,.70);return
    body=['ca9c61','c88e56','','e6b949','e9d8bb','7494a4'][idx]
    group(6,(x,y,z))
    oval(x,y+.32,z,.26,.31,.29,body)
    oval(x-.09,y+.65,z+.06,.25,.235,.22,body)
    for side in (-1,1):
        oval(x-.09+.10*side,y+.68,z+.25,.034,.044,.027,'39362e')
    if idx in (0,1,4):
        for side in (-1,1):
            dx=x-.09+side*.205
            if idx==0:oval(dx,y+.63,z+.1,.09,.19,.12,'98673f')
            elif idx==1:tube((dx,y+.78,z+.04),(dx,y+1.01,z+.03),.109,.005,body,3)
            else:oval(dx,y+.96,z+.01,.07,.23,.08,body)
            oval(x+.15*side,y+.10,z+.15,.105,.09,.14,body)
        oval(x-.09,y+.59,z+.26,.106,.078,.07,'edd3ac');oval(x-.09,y+.615,z+.315,.038,.036,.029,'47382c')
    else:
        tube((x-.1,y+.62,z+.23),(x-.11,y+.60,z+.42),.076,.015,'cc8b45')
        for side in (-1,1):oval(x+side*.24,y+.36,z,.066,.16,.14,body)
    group()
def neon_city():
    box(0,-.15,0,80,.3,80,'263552')
    rng=random.Random(2100)
    for z in (-8,-5.6,-3.4):
        for ix in range(-5,6):
            x=ix*1.45+rng.uniform(-.2,.2); h=rng.uniform(2.1,6.8)
            shade=rng.choice(['425787','354c80','753f74','405d86'])
            box(x,h/2,z,1.03,h,.93,shade)
            tube((x,h,z),(x,h+.65,z),.47,.30,shade)
            for level in range(1,int(h*3)):
                tint='97f8ef' if ix%3 else 'ffbc9b'
                box(x,.3*level,z+.478,.67,.035,.025,tint)
    # Elevated transit platform and neon train.
    for x in (-4,-1,2,5):box(x,.43,-.52,.26,.86,.44,'565a82')
    box(0,.91,-.52,14,.16,.83,'a8c7c8')
    for z in (-.85,-.2):box(0,1.03,z,14,.07,.06,'66f2e6')
    group(1)
    oval(0,1.48,-.52,2.03,.49,.48,'f1cccc',22,8)
    oval(-.23,1.65,-.51,1.58,.32,.48,'506484',20,8)
    for x in (-1.25,-.85,-.45,-.05,.35,.75,1.15):box(x,1.62,-.04,.26,.22,.03,'8de3f1')
    group()
    for x in (-3.8,3):
        tube((x,0,1.7),(x,1.85,1.7),.055,.045,'91b5c5')
        oval(x,1.89,1.7,.14,.13,.14,'ffe7a1')
def sweet_shop():
    box(0,-.13,0,55,.26,55,'a7ceaf')
    box(0,.03,1.7,7,.12,1.0,'f7d3b1')
    # A cream-layered cake counter and a berry dome.
    for y,r,h,col in [(.12,2.0,.16,'eeb59c'),(.65,1.68,1.05,'ffe2b3'),(1.26,1.78,.22,'eba4aa'),(1.49,1.63,.22,'fff0cf')]:
        tube((0,y-h/2,-.46),(0,y+h/2,-.46),r,r,col,32)
    oval(0,1.55,-.46,1.58,1.28,1.56,'db5871',28,14)
    for a in range(18):
        angle=a*math.pi/9
        oval(1.51*math.cos(angle),1.81,-.46+1.51*math.sin(angle),.065,.10,.065,'ffe2a6')
    for i in range(6):
        angle=i*math.pi/3
        oval(.36*math.cos(angle),2.72,-.46+.36*math.sin(angle),.47,.11,.43,'79a27c')
    box(0,.56,1.16,.63,1.05,.12,'996456')
    box(0,.74,1.235,.41,.47,.03,'bdd9cb')
    for side in (-1,1):
        box(side*.92,.66,.89,.48,.55,.13,'a6d5d5')
        for j in range(4):box(side*.92+(j-1.5)*.17,1.03,1.01,.17,.14,.4,['ee8da3','fff0cc'][j%2])
    for x,z in [(-2.65,-.9),(2.8,-1.7),(-3.4,-4),(3.6,-4.8)]:
        tube((x,0,z),(x,1.85,z),.09,.07,'bb927c')
        for dx,dy,dz in [(-.33,0,0),(.3,.1,0),(0,.43,0)]:
            oval(x+dx,1.8+dy,z+dz,.55,.58,.55,'eaa6cb',12,6)
def colonel():
    box(0,-.12,0,40,.24,40,'acb87c')
    box(0,.04,0,3.8,.14,2,'dfc89c')
    # Wooden palisade, command post and regimental flag.
    for i in range(25):
        x=(i-12)*.32
        tube((x,0,-2.3),(x,1.14,-2.3),.17,.16,'b18c59')
        tube((x,1.14,-2.3),(x,1.39,-2.3),.16,.01,'d6ae77')
    for x in (-3.3,3.3):
        hut(x,-2.68,1.12)
    tube((2,0,-1.8),(2,3.47,-1.8),.06,.04,'c5aa7e')
    box(2.49,3.03,-1.8,.93,.55,.04,'526850');oval(2.49,3.03,-1.76,.13,.14,.03,'f6d37e')
    group(6,(0,0,0))
    for side in (-1,1):
        oval(side*.30,.22,.1,.32,.15,.43,'eaa945')
    oval(0,.89,0,.73,.79,.64,'536653',20,10)
    oval(0,1.78,.06,.67,.60,.61,'ffedcf',24,12)
    oval(0,1.58,.58,.38,.145,.31,'f4af55',20,8)
    for side in (-1,1):
        oval(side*.257,1.86,.61,.083,.104,.046,'343c37')
        oval(side*.257-.018,1.89,.651,.022,.025,.012,'fff5d8')
        oval(side*.68,1.03,.02,.2,.46,.24,'657b5f')
        box(side*.57,1.26,.06,.32,.1,.36,'e4c77f')
    tube((0,2.13,.05),(0,2.34,.05),.68,.76,'586d55',30)
    oval(0,2.12,.57,.63,.071,.30,'354439',20,8)
    oval(0,2.23,.75,.108,.12,.023,'f6d381')
    for y in (.78,.98,1.18):oval(0,y,.605,.05,.055,.025,'ebca78')
    tube((-.81,.08,.45),(-.81,1.12,.45),.045,.055,'765643')
    oval(-.81,1.14,.45,.095,.081,.08,'dcc78f')
    group()

def write(stem):
    (root/(stem+'.bin.gz')).write_bytes(gzip.compress(verts,compresslevel=9,mtime=0));verts.clear();group()
for i,fn in [(6,bus),(7,rice),(8,yard),(9,neon_city),(11,sweet_shop),(13,colonel)]:fn();write('world'+str(i))
for i in range(6):companion(i);write('pet'+str(i))
