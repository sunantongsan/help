'use strict';
const $=q=>document.querySelector(q);
const house=window.House;
const pets=['น้องหมา','น้องแมว','เจ้าทุย','น้องเป็ด','น้องกระต่าย','น้องนก'];
const scenes=['เช้าที่ชานบ้าน','ตลาดริมน้ำ','ร้านชำปากซอย','เย็นที่ปลายนา','วันฝนพรำ','สวนพระจันทร์','รถเมล์หน้ายาว','ลงแขกดำนา','ลานเล่นของเด็ก','มหานครยามเย็น','สถานีบนดวงจันทร์','ร้านขนมสตรอว์เบอร์รี','บ้านต้นไม้เหนือเมฆ','ผู้พันเป็ดออกตรวจ','ป้อมช่างเป็ด'];
const icons={
 house:'M3 11 12 4l9 7 M5 10v10h14V10 M10 20v-6h4v6', flower:'M12 12c-11-11 4-14 2-3 9-8 13 6 2 6 4 11-9 11-8 1-10 2-11-10-1-7Z',grid:'M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z',voice:'M9 5a3 3 0 016 0v6a3 3 0 01-6 0z M5 11a7 7 0 0014 0 M12 18v4 M8 22h8',volume:'M3 10h4l5-4v12l-5-4H3z M16 8q4 4 0 8 M19 5q7 7 0 14',mute:'M3 10h4l5-4v12l-5-4H3z M16 9l6 6 M22 9l-6 6', wallet:'M3 7l13-4 2 4 M3 7h18v13H3z M16 11h5v5h-5z',mail:'M3 5h18v14H3z M4 6l8 7 8-7',shield:'M12 3l8 3v6q0 6-8 10-8-4-8-10V6z M12 8v6 M12 17h.1',phone:'M6 3l4 4-2 3q2 4 6 6l3-2 4 4-2 3Q6 21 3 7z',clock:'M12 3a9 9 0 100 18 9 9 0 000-18 M12 7v6l4 2',user:'M12 3a4 4 0 100 8 4 4 0 000-8 M4 21v-2a8 6 0 0116 0v2',spark:'M12 2l2.5 7.5L22 12l-7.5 2.5L12 22l-2.5-7.5L2 12l7.5-2.5z',apps:'M3 4h7v7H3z M14 4h7v7h-7z M3 15h7v6H3z M14 15h7v6h-7z'};
function icon(k){return '<svg aria-hidden="true" class="icon" viewBox="0 0 24 24"><path d="'+icons[k]+'"/></svg>'}
const toolsList=[
 ['wallet','เงินในซิม','ฟังรายการเงินเข้าและเงินออก'],['mail','อ่านข้อความเข้า','ฟังข้อความ และปิดบังรหัส OTP'],['shield','เตือนข้อความเสี่ยง','ฟังคำเตือนก่อนตัดสินใจ'],['user','ช่วยจำเบอร์','บันทึกชื่อและเบอร์ในรายชื่อ'],['apps','เปิดแอป','เรียก LINE หรือ YouTube'],['spark','ถามน้องได้เลย','เปิด Gemini เพื่อคุยต่อ'],['clock','น้องช่วยจำนัด','จดนัดและตั้งเวลาเตือน'],['phone','หาเบอร์คนในบ้าน','ดูชื่อและเบอร์ก่อนกดโทร']];
function load(key,fallback){try{return JSON.parse(localStorage.getItem(key))??fallback}catch{return fallback}}
function save(key,value){try{localStorage.setItem(key,JSON.stringify(value))}catch{}}
let pet=load('pet',0), scene=load('scene',6), voiced=load('voiced',true), page='home', contact=load('contact',null), appts=load('appointments',[]), activeTool=-1;
function art(key,i){if(patch.bundled&&patch.images?.[key+i])return 'frozen-theme/'+key+i+'.webp';if(patch.images?.[key+i])return 'https://theme-assets.invalid/'+patch.revision+'/'+key+i;return 'art/'+key+i+'.webp'}
function esc(s){return String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))}
function action(label,fn,cls='cta'){const b=document.createElement('button');b.className=cls;b.textContent=label;b.onclick=fn;$('#sheet-body').append(b);return b}
function panel(text){const div=document.createElement('div');div.className='panel';div.textContent=text;$('#sheet-body').append(div)}
function toast(t){const v=$('#toast');v.textContent=t;v.hidden=false;clearTimeout(toast.timer);toast.timer=setTimeout(()=>v.hidden=true,4200)}
function speak(t){if(!voiced)return;if(house){house.say(t);return}if(window.speechSynthesis){const u=new SpeechSynthesisUtterance(t);u.lang='th-TH';u.rate=.9;speechSynthesis.cancel();speechSynthesis.speak(u)}}
function modal(title,html=''){const d=$('#sheet');if(d.open)d.close();$('#sheet-title').textContent=title;$('#sheet-body').innerHTML=html;d.showModal();d.scrollTop=0}
function closeSheet(){if($('#sheet').open)$('#sheet').close()}
const themeOrder=[6,7,8,0,1,2,3,4,5];
const palettes=['#34563f','#345b59','#785338','#4d6640','#4d5b65','#38485a','#834b36','#496b53','#71603c'];
const bundledCollections=[
 {title:'ย้อนยุค',subtitle:'วิถีไทยเมื่อวันวาน',cover:6,ids:themeOrder},
 {title:'อนาคต',subtitle:'มหานครและดวงดาว',cover:9,ids:[9,10]},
 {title:'การ์ตูน',subtitle:'โลกขนมและก้อนเมฆ',cover:11,ids:[11,12]},
 {title:'เกมเป็ดเป็ด',subtitle:'กองทัพ Nova Duck',cover:13,ids:[13,14]}
];
let patch={},collections=bundledCollections;
function readThemeContent(){
 if(!house?.themeContent)return;
 try{
  const next=JSON.parse(house.themeContent());
  if(next.schema!==1||!Array.isArray(next.collections)||next.collections.length!==4)return;
  patch=next;
  collections=bundledCollections.map((group,i)=>({...group,...next.collections[i],ids:group.ids}));
 }catch{}
}
readThemeContent();
window.themeContentChanged=()=>{
 readThemeContent();
 if(page==='home'&&collection===null&&!$('#sheet').open)render();
};
const familyOf=id=>id<9?0:id<11?1:id<13?2:3;
const hasWorld=id=>[6,7,8,9,11,13].includes(id);
const clockTime=()=>new Date().toLocaleTimeString('th-TH',{hour:'2-digit',minute:'2-digit',hourCycle:'h23'});
const dockKeys=['phone','clock','user'];
const swatches=['#82492f','#244175','#944868','#49543a'];
let collection=null, mode=load('mode','paint'), screenPreview=false;
const identities=[
 {name:'เรือนวันวาน',mark:'bus'}, {name:'สถานีอรุณ',mark:'orbit'},
 {name:'สวนขนม',mark:'berry'}, {name:'กองบัญชาการเป็ด',mark:'duck'}
];
Object.assign(icons,{
 bus:'M3 7q0-2 2-2h12v11H3z M17 9h3l2 4v3h-5 M6 8h3v3H6z M12 8h2v3h-2z M5 18a2 2 0 104 0 2 2 0 10-4 0 M16 18a2 2 0 104 0 2 2 0 10-4 0',
 orbit:'M8 13a5 5 0 1010-2 5 5 0 10-10 2 M8 9c-9 6-7 11 4 7 10-4 14-11 5-8 M4 4v3 M2.5 5.5h3',
 berry:'M12 8C1 4 4 16 10 21q2 2 4 0c6-5 9-17-2-13z M12 8l-4-4 4 1 2-3 1 4 4-1-4 4 M8 12h.1 M14 12h.1 M10 16h.1 M15 16h.1',
 duck:'M3 13q5 2 8-1c-2-5 1-9 5-8q4 1 4 5l3 1-4 2c-1 6-5 9-10 8-4-1-6-3-6-7z M16 8h.2 M7 15q3 3 6 0'
});
let skin=load('interfaceSkin',familyOf(scene));
if(!Number.isInteger(skin)||!identities[skin])skin=0;
function sceneForSkin(i){
 const selected=load('skinScene'+i,scene);
 return collections[i].ids.includes(selected)?selected:collections[i].cover;
}
scene=sceneForSkin(skin);
mode=hasWorld(scene)?load('skinMode'+skin,scene===load('scene',6)?mode:'paint'):'paint';
function syncSkin(){
 document.body.dataset.skin=String(skin);
 $('#identity-mark').innerHTML=icon(identities[skin].mark);
 $('#identity-name').textContent=identities[skin].name;
 if(house?.interfaceSkin)house.interfaceSkin(skin);
}
function selectSkin(i){
 skin=i;scene=sceneForSkin(i);mode=load('skinMode'+i,'paint');
 if(!hasWorld(scene))mode='paint';
 save('interfaceSkin',i);collection=null;screenPreview=false;
 showPage('home');
}
function openCollection(i){
 if(i!==skin)selectSkin(i);
 collection=i;page='home';screenPreview=true;closeSheet();render();window.scrollTo(0,0);
}
function catalog(){
 const day=new Date().toLocaleDateString('th-TH',{weekday:'long',day:'numeric',month:'long'});
 const tabs=collections.map((f,i)=>({f,i})).sort((a,b)=>(a.f.position??a.i)-(b.f.position??b.i)).map(({f,i})=>
 '<button data-family="'+i+'" aria-label="เปิดธีม'+esc(f.title)+' · '+esc(f.subtitle)+'" aria-pressed="'+(i===skin)+'">'+icon(identities[i].mark)+'<span>'+esc(f.title)+'</span></button>').join('');
 return '<section class="skin-palette"><h2>'+esc(patch.heading||'เลือกธีมหน้าจอ')+'</h2><div class="skin-tabs">'+tabs+'</div></section>'+
 '<section class="art-clock"><img src="'+portrait(scene)+'" alt="'+scenes[scene]+'"><div class="face"><strong class="live-time">'+clockTime()+'</strong><span>'+day+'</span></div><div class="art-caption">'+icon(identities[skin].mark)+'<b>'+scenes[scene]+'</b></div></section>'+
 '<div class="home-actions"><button class="cta" id="use-home">'+icon('house')+' ชุดวิดเจ็ตและไอคอน</button><button class="secondary" id="choose-scene">'+icon('grid')+' เลือกฉาก</button></div>'+
 '<button class="secondary" id="apply-theme">'+(mode==='3d'?'ตั้งวอลเปเปอร์ 3D':'ตั้งเป็นวอลเปเปอร์')+'</button>'+
 '<div class="companion-actions"><button id="talk"><img src="'+art('pets',pet)+'" alt=""><span>คุยกับ'+pets[pet]+'</span>'+icon('voice')+'</button><button data-tool="7">'+icon('phone')+'<span>คนในบ้าน</span></button><button data-tool="6">'+icon('clock')+'<span>นัดหมาย</span></button></div>';
}
if(/^#skin-[0-3]$/.test(location.hash)){skin=Number(location.hash.slice(-1));scene=sceneForSkin(skin)}
if(location.hash==='#paint')mode='paint';
if(location.hash==='#3d'){skin=0;scene=6;collection=0;mode='3d'}
function portrait(i){return art(i>=6?'portrait':'scenes',i)}
function gallery(){
 return '<div class="theme-grid">'+collections[familyOf(scene)].ids.map(i=>'<button class="theme-tile" data-choice="scenes" data-id="'+i+'" aria-pressed="'+(i===scene)+'"><img src="'+portrait(i)+'" alt=""><span>'+scenes[i]+'</span>'+(hasWorld(i)?'<em>3D</em>':'')+'</button>').join('')+'</div>';
}
function stage(){
 const can3d=hasWorld(scene);
 const date=new Date();
 const time=date.toLocaleTimeString('th-TH',{hour:'2-digit',minute:'2-digit'});
 return '<section class="poster family-'+familyOf(scene)+(screenPreview?' phone-view':'')+'"><img class="scene-art" src="'+portrait(scene)+'" alt="'+scenes[scene]+'">'+
  (mode==='3d'&&can3d?'<canvas id="village" tabindex="0" aria-label="ฉากสามมิติ ลากซ้ายขวาเพื่อหมุน"></canvas>':'')+
  '<div class="poster-shade"></div><div class="mode-switch"><button data-mode="paint" aria-pressed="'+(mode==='paint')+'">ภาพวาด</button>'+
  (can3d?'<button data-mode="3d" aria-pressed="'+(mode==='3d')+'">ฉาก 3D</button>':'')+'</div>'+
  '<button class="view-btn" id="screen-preview">'+(screenPreview?'ปิดตัวอย่าง':'ลองบนหน้าจอ')+'</button>'+
  (screenPreview?'<div class="sample-clock"><strong>'+time+'</strong>'+date.toLocaleDateString('th-TH',{weekday:'long',day:'numeric',month:'long'})+'</div>':'')+
  '<img class="poster-pet" src="'+art('pets',pet)+'" alt="'+pets[pet]+'">'+
  (screenPreview?'<div class="sample-dock" aria-label="ตัวอย่างตำแหน่งไอคอน">'+dockKeys.map(k=>'<i>'+icon(k)+'</i>').join('')+'</div>':
  '<div class="poster-title"><div>'+esc(collections[familyOf(scene)].title)+'</div><h1>'+scenes[scene]+'</h1><span>'+pets[pet]+' · '+(mode==='3d'?'ลากภาพเพื่อหมุน':'วอลเปเปอร์ภาพวาด')+'</span></div>')+'</section>';
}
function saveSelection(){
 save('pet',pet);save('scene',scene);save('mode',mode);
}
function applyTheme(){
 closeSheet();
 if(!house){
  saveSelection();modal('ตัวอย่างวอลเปเปอร์');panel('เปิดแอปบ้านธีมบน Android เพื่อตั้งภาพนี้บนโทรศัพท์');return;
 }
 house.setSelectedWallpaper(scene,pet,mode==='3d'&&hasWorld(scene)?'3d':'paint');
}
window.wallpaperApplied=(id,friend,kind)=>{
 save('scene',id);save('pet',friend);save('mode',kind==='3d'?'3d':'paint');
};
function accessories(){
 modal('วิดเจ็ตและทางลัด');
 if(!house){panel('เปิดแอป Android เพื่อเพิ่มวิดเจ็ตหรือไอคอน');return}
 action('เพิ่มวิดเจ็ตนาฬิกาและเพื่อน',()=>{saveSelection();house.chooseTheme(pet,scene,mode);closeSheet();house.widget()});
 action('เพิ่มไอคอนทางลัด',()=>{modal('เลือกไอคอนบนหน้าจอ');['โทรศัพท์','นัดหมาย','คนในบ้าน'].forEach((t,i)=>action(t,()=>{closeSheet();house.pinIcon(i,familyOf(scene))},'secondary'))},'secondary');
 action('ตั้งวอลเปเปอร์ภาพเคลื่อนไหว',()=>{closeSheet();house.setSelectedWallpaper(scene,pet,'panorama')},'secondary');
}
function applyButton(){return '<button class="cta wallpaper-cta" id="use-home">'+icon('house')+' ชุดวิดเจ็ตและไอคอน</button><button class="secondary" id="apply-theme">'+(mode==='3d'?'ตั้งวอลเปเปอร์ 3D':'ตั้งเป็นวอลเปเปอร์')+'</button>'}
function startWorld(){
 const canvas=$('#village');
 if(!canvas)return;
 if(VillageView.mount(canvas,scene,pet)){$('.poster').classList.add('running-3d')}
 else{
    canvas.hidden=true;
    const hint=$('.poster-title span');
    if(hint)hint.textContent='ภาพวาดสำรอง · เครื่องนี้แสดงตัวอย่าง 3D ไม่ได้';
    toast('เครื่องนี้แสดงตัวอย่าง 3D ไม่ได้ จึงแสดงภาพวาดค่ะ');
 }
}
function row(i,description){const [k,t,d]=toolsList[i];return '<button class="row" data-tool="'+i+'"><span class="ico '+(i===2?'alert':i===0?'gold':'')+'">'+icon(k)+'</span><span><strong>'+t+'</strong><small>'+esc(description||d)+'</small></span><span class="arrow">›</span></button>'}
function choices(type,items,current){return '<div class="choice-grid">'+items.map((v,i)=>'<button aria-pressed="'+(i===current)+'" class="choice '+(type==='scenes'?'theme':'')+'" data-choice="'+type+'" data-id="'+i+'"><img loading="lazy" alt="" src="'+art(type,i)+'">'+v+'</button>').join('')+'</div>'}
function render(){
 VillageView.stop();
 const root=$('#content');
 document.body.dataset.page=page;
 syncSkin();
 if(page==='home'&&collection===null)root.innerHTML=catalog();
 if(page==='home'&&collection!==null)root.innerHTML='<div class="collection-title"><button data-page="home" aria-label="กลับไปเลือกธีม">‹</button><h1>'+esc(collections[collection].title)+'</h1></div>'+applyButton()+stage()+'<h2 class="variant-name">'+scenes[scene]+'</h2>'+'<div class="theme-actions"><button class="secondary" id="accessories">'+icon('grid')+' วิดเจ็ตและทางลัด</button><button class="secondary" id="edit-pet">'+icon('user')+' เปลี่ยนเพื่อน</button></div><div class="section"><h2>เลือกฉากของคุณ</h2><span class="sub">'+collections[collection].ids.length+' ฉาก</span></div>'+gallery();
 if(page==='dress')root.innerHTML='<div class="pagehead"><h1>เลือกเพื่อนประจำธีม</h1></div>'+choices('pets',pets,pet)+'<div class="section"><h2>'+scenes[scene]+' กับ'+pets[pet]+'</h2></div>'+applyButton()+stage()+'<button class="secondary" id="full-art">ดูภาพวาดเต็ม</button>';
 if(page==='tools')root.innerHTML='<div class="pagehead"><h1>ตัวช่วยประจำบ้าน</h1></div><button class="talk" id="talk"><span class="ico">'+icon('voice')+'</span><strong>คุยกับ'+pets[pet]+'</strong></button><div class="items">'+toolsList.map((_,i)=>row(i)).join('')+'</div>';
 startWorld();
 document.querySelectorAll('nav button[data-page]').forEach(b=>{if(b.dataset.page===page)b.setAttribute('aria-current','page');else b.removeAttribute('aria-current')});
 $('#sound').innerHTML=icon(voiced?'volume':'mute');$('#sound').setAttribute('aria-pressed',voiced);
}
function showPage(p){if(!['home','dress','tools'].includes(p))return;closeSheet();page=p;if(p==='home')collection=null;render();window.scrollTo(0,0)}

function hear(title,t){panel(t);speak(t);action('ฟังอีกครั้ง',()=>speak(t),'secondary')}
const risk='ระวังก่อนโอนค่ะ คนส่งอ้างว่าเป็นลูก เปลี่ยนเบอร์ และขอเงินด่วน ลองโทรถามที่เบอร์เดิมก่อนนะคะ';
const msg='นิดส่งข้อความมาค่ะ แม่ เย็นนี้หนูแวะไปหา';
function tool(i){activeTool=i;modal(toolsList[i][1]);switch(i){
case 0:$('#sheet-body').innerHTML='<div class="kind">ข้อมูลจำลอง · ซิมเติมเงิน</div><div class="panel"><small>ยอดคงเหลือตัวอย่าง</small><div class="balance">85 บาท</div><div class="event">09.00 · เติมเงิน +100 บาท</div><div class="event">10.00 · ต่อแพ็กเน็ต −30 บาท</div><div class="event">13.00 · ค่าข่าว −5 บาท</div></div>';hear('', 'ตัวอย่างค่ะ เมื่อเช้ามี 20 บาท เติม 100 บาท หักค่าเน็ต 30 บาท และค่าข่าว 5 บาท เหลือ 85 บาทค่ะ');action('ลองฟังกรณีไม่ทราบสาเหตุ',()=>{const t='ยอดตัวอย่างลดลง 5 บาท ยังไม่มีรายละเอียดว่าหักค่าอะไรค่ะ';panel(t);speak(t)});break;
case 1:panel('ตัวอย่างข้อความจากแถบแจ้งเตือน');hear('',msg);action('ลองข้อความ OTP',()=>{modal('แจ้งเตือน OTP');hear('','มีรหัส OTP เข้ามาค่ะ กรุณาเปิดข้อความดูด้วยตัวเองนะคะ')});break;
case 2:panel('ข้อความตัวอย่าง · “แม่ นี่เบอร์ใหม่ โอนเงินให้หน่อย ด่วน”');hear('',risk);action('หาเบอร์คนในบ้าน',()=>tool(7));break;
case 3:panel('ลองบอกชื่อและกรอกเบอร์ แล้วเปิดสมุดโทรศัพท์เพื่อยืนยันการบันทึก รุ่นนี้ยังไม่ดึงเบอร์หลังวางสาย');$('#sheet-body').insertAdjacentHTML('beforeend','<label>ชื่อที่จำง่าย<input id="person" maxlength="60" autocomplete="off"></label><label>หมายเลขโทรศัพท์<input id="number" type="tel" inputmode="tel" maxlength="20"></label>');action('พูดชื่อ',()=>listen('name'),'secondary');action('บันทึกลงรายชื่อ',()=>{const n=$('#person').value.trim(),p=$('#number').value.trim();if(!n||!/^\+?[\d ()-]{5,20}$/.test(p)){toast('กรุณาระบุชื่อและเบอร์โทรศัพท์');return}if(house)house.insert(n,p);else toast('การบันทึกลงสมุดโทรศัพท์ใช้ได้ในแอป Android')});break;
case 4:panel('เลือกแอปที่จะเปิด หรือพูดว่า “เปิดไลน์”');['LINE','YouTube'].forEach((label,j)=>action(label,()=>openExternal(j?'youtube':'line')));break;
case 5:panel('น้องจะเปิด Gemini แล้วหยุดฟัง ให้คุณคุยกับ Google ต่อ เครื่องที่ยังไม่มีแอปจะมีทางไปหน้าติดตั้ง');action('เปิด Gemini',()=>openExternal('gemini'));break;
case 6:appointmentPanel();break;
case 7:family();break;
}}
function openExternal(k){if(house){house.openApp(k)}else toast('ลองเปิดแอปบนรุ่น Android')}
window.installOffer=()=>{modal('ติดตั้ง Gemini');panel('เครื่องนี้ยังไม่มีแอป Gemini เปิดหน้าติดตั้งของ Google ได้เลย');action('เปิด Play Store',()=>house.installGemini())};
function family(){
 if(contact){panel(contact.name+' · '+contact.phone);action('โทรหา'+contact.name,()=>{if(house)house.dial(contact.phone);else toast('เปิดหน้าปัดโทรศัพท์ได้ในรุ่น Android')});action('เปลี่ยนคนที่ไว้ใจ',pick,'secondary')}
 else{panel('เลือกเบอร์เดิมที่คุณไว้ใจไว้หนึ่งครั้ง น้องจะแสดงชื่อและเบอร์ให้ก่อนโทรทุกครั้ง');action('เลือกคนจากสมุดโทรศัพท์',pick);action('ลองดูตัวอย่าง',()=>{modal('คนในบ้าน · ตัวอย่าง');panel('นิด (ลูกสาว) · 08X-XXX-1234');action('โทรหานิด · ทดลอง',()=>toast('ตัวอย่างเท่านั้น ยังไม่มีการโทรออก'))},'secondary')}
}
function pick(){if(house)house.pick();else toast('เปิดสมุดโทรศัพท์ได้ในรุ่น Android')}
window.picked=(name,phone)=>{contact={name,phone};save('contact',contact);tool(7)};
function appointmentPanel(){
 $('#sheet-body').innerHTML='<label>นัดเรื่องอะไร<input id="subject" maxlength="100" placeholder="เช่น ไปตลาดกับลูก"></label><label>วันและเวลาเตือน<input id="when" type="datetime-local"></label>';
 action('พูดชื่อนัด',()=>listen('appointment'),'secondary');action('บันทึกนัด',()=>{const text=$('#subject').value.trim(),at=new Date($('#when').value).getTime();if(!text||!(at>Date.now())){toast('ใส่ชื่อนัดและเลือกเวลาในอนาคต');return}const item={id:Date.now(),text,at};appts.push(item);save('appointments',appts);if(house)house.remind(String(item.id),text,at);tool(6);toast(house?'บันทึกนัดแล้ว':'บันทึกนัดในตัวอย่างนี้แล้ว')});
 for(const a of [...appts].sort((x,y)=>x.at-y.at)){panel(a.text+' · '+new Date(a.at).toLocaleString('th-TH',{dateStyle:'medium',timeStyle:'short'}));action('ยกเลิกนัดนี้',()=>{if(house)house.cancelReminder(String(a.id));appts=appts.filter(x=>x.id!==a.id);save('appointments',appts);tool(6)},'secondary')}
}
function command(t){const rules=[[/เบอร์ลูก|เบอร์ญาติ|หาลูก|คนในบ้าน|ลูกสาว|โทรหา/,7],[/เงิน|ยอด|ซิม|หัก/,0],[/โกง|เสี่ยง|หลอก/,2],[/ข้อความ|ไลน์เข้า|อ่าน/,1],[/บันทึกเบอร์|จำเบอร์|จำชื่อ/,3],[/นัด|เตือน/,6],[/กูเกิล|กูเกิ้ล|ถาม|ข่าว|มินิ/,5],[/เปิดแอป/,4]];
 const requested=[/ย้อนยุค|ธีมเก่า/,/อนาคต/,/การ์ตูน/,/เป็ดเป็ด|เกมเป็ด/].findIndex(r=>r.test(t));
 if(requested>=0)selectSkin(requested);
 if(/ตั้ง(?:เป็น)?วอลเปเปอร์/.test(t)){applyTheme();return}
 if(requested>=0)return;
 if(/แต่งบ้าน|เลือกเพื่อน|เลือกฉาก/.test(t)){showPage('dress');return}
 if(/เปิดไลน์|เปิดไลน|เปิดยูทู[บป]/.test(t)){openExternal(t.includes('ไล')?'line':'youtube');return}
 if(/หยุด|พอก่อน/.test(t)){closeSheet();stopSound();return}
 for(const [r,i] of rules){if(r.test(t)){if(i===5&&house)openExternal('gemini');else tool(i);return}}
 talkPanel();toast('น้องยังไม่เข้าใจ ลองใช้คำสั่งด้านล่างได้ค่ะ')
}
function talkPanel(){modal('คุยกับ'+pets[pet]);panel('ลองพูดคำสั่งสั้น ๆ หรือเลือกประโยคด้านล่าง');action('เริ่มพูด',()=>listen('command'));for(const t of ['หาเบอร์ลูกให้หน่อย','ดูเงินในซิม','แต่งบ้าน'])action(t,()=>command(t),'secondary')}
function stopSound(){if(house)house.stopSpeech();else window.speechSynthesis?.cancel()}
function listen(mode){stopSound();if(house){house.listen(mode);return}const R=window.SpeechRecognition||window.webkitSpeechRecognition;if(!R){toast('เครื่องนี้ยังไม่มีระบบฟังเสียง เลือกคำสั่งตัวอย่างได้');return}try{const r=new R();r.lang='th-TH';r.onresult=e=>window.heard(mode,e.results[0][0].transcript);r.onerror=()=>toast('ยังไม่ได้ยินเสียง ลองใหม่หรือเลือกคำสั่งตัวอย่าง');r.start()}catch{toast('เริ่มฟังเสียงไม่ได้')}}
window.heard=(mode,t)=>{if(mode==='name'&&$('#person'))$('#person').value=t;else if(mode==='appointment'&&$('#subject'))$('#subject').value=t;else if(mode==='command')command(t)};
window.notice=toast;
window.nativeBack=()=>{if($('#sheet').open){closeSheet();return true}if(page!=='home'||collection!==null){showPage('home');return true}return false};
document.addEventListener('click',e=>{const b=e.target.closest('button');if(!b)return;
 if(b.dataset.page)showPage(b.dataset.page);
 else if(b.dataset.family!==undefined)selectSkin(Number(b.dataset.family));
 else if(b.id==='choose-scene')openCollection(skin);
 else if(b.dataset.tool!==undefined)tool(Number(b.dataset.tool));
 else if(b.dataset.mode){mode=b.dataset.mode;save('skinMode'+skin,mode);render()}
 else if(b.id==='screen-preview'){screenPreview=!screenPreview;render()}
 else if(b.id==='use-home'){if(house?.openStudio)house.openStudio(scene);else{modal('ธีมหน้าหลัก');panel('เปิดบ้านธีมบน Android เพื่อเพิ่มวิดเจ็ต ไอคอน และวอลเปเปอร์')}}
 else if(b.id==='apply-theme'){applyTheme()}
 else if(b.id==='accessories'){accessories()}
 else if(b.id==='edit-pet'){showPage('dress')}
 else if(b.dataset.choice){if(b.dataset.choice==='pets'){pet=+b.dataset.id;save('pet',pet)}else{scene=+b.dataset.id;if(!hasWorld(scene))mode='paint';save('skinScene'+skin,scene);save('skinMode'+skin,mode);window.scrollTo(0,0)}render()}
 else if(b.id==='full-art'){modal(scenes[scene]);const img=document.createElement('img');img.src=scene>=9?portrait(scene):art('scenes',scene);img.alt=scenes[scene];img.style.width='100%';$('#sheet-body').append(img)}
 else if(b.id==='talk'){talkPanel();if(house)listen('command')}
 else if(b.id==='close'){closeSheet();stopSound()}
 else if(b.id==='sound'){voiced=!voiced;save('voiced',voiced);stopSound();render();toast(voiced?'เปิดเสียงผู้ช่วยแล้ว':'ปิดเสียงผู้ช่วยแล้ว')}
});
$('#sheet').addEventListener('click',e=>{if(e.target===$('#sheet'))closeSheet()});
setInterval(()=>{document.querySelectorAll('.live-time,.sample-clock strong').forEach(e=>e.textContent=clockTime())},15000);
document.querySelectorAll('[data-icon]').forEach(x=>x.innerHTML=icon(x.dataset.icon));render();
