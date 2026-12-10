// Run inside Chromium against the distributable HTML.
function click(selector) {
    const item = document.querySelector(selector);
    if (!item) throw Error('Missing element ' + selector);
    item.click();
}
function check(value, message) {
    if (!value) throw Error(message);
}
try {
    click('#sound');
    check(document.querySelectorAll('[data-family]').length===4,'Four theme collections');
    for(let family=1;family<=3;family++){
        click('[data-family="'+family+'"]');
        check(document.body.dataset.skin===String(family)&&localStorage.getItem('interfaceSkin')===String(family),'Applied interface skin');
        click('nav button[data-page="tools"]');
        check(document.body.dataset.skin===String(family),'Assistant uses selected skin');
        click('nav button[data-page="home"]');click('#choose-scene');
        check(document.querySelectorAll('[data-choice="scenes"]').length===2,'New collection scenes');
        check(!document.querySelector('#village'),'Painting preview');
        click('[data-mode="3d"]');
        check(document.querySelector('.running-3d canvas'),'Collection WebGL diorama');
        click('[data-choice="scenes"]:last-child');
        click('#apply-theme');
        check(Number(localStorage.getItem('scene'))===8+family*2,'Save new theme');
        click('#close');click('nav button[data-page="home"]');
    }
    click('[data-family="0"]');click('#choose-scene');
    check(document.querySelectorAll('[data-choice="scenes"]').length === 9, 'Scene gallery');
    click('[data-choice="scenes"][data-id="7"]');
    click('[data-mode="3d"]');
    check(document.querySelector('.running-3d canvas'), 'Actual WebGL scene');
    check(document.querySelector('.sample-clock'), 'Home screen preview');
    click('#screen-preview');
    click('#edit-pet');
    check(document.querySelectorAll('[data-choice="pets"]').length === 6, 'Pet choices');
    click('[data-choice="pets"][data-id="2"]');
    click('#apply-theme');
    check(localStorage.getItem('pet') === '2' && localStorage.getItem('scene') === '7' && localStorage.getItem('mode') === '"3d"', 'Apply theme');
    click('#close');
    click('#full-art');
    check(document.querySelector('#sheet').open && document.querySelector('#sheet-body img'), 'Full scene preview');
    click('#close');
    click('nav button[data-page="home"]');
    click('[data-family="0"]');click('#choose-scene');
    click('[data-choice="scenes"][data-id="1"]');
    check(!document.querySelector('[data-mode="3d"]'), 'Painting-only scene');
    click('nav button[data-page="tools"]');
    for (let i=0;i<8;i++) {
        click('[data-tool="'+i+'"]');
        check(document.querySelector('#sheet').open, 'Missing tool '+i);
        if (i === 1) {
            document.querySelector('#sheet-body .cta').click();
            check(document.querySelector('#sheet-body').textContent.includes('OTP'), 'OTP warning');
            check(!/\d/.test(document.querySelector('#sheet-body').textContent), 'Exposed code');
        }
        if (i === 6) {
            document.querySelector('#subject').value='นัดทดสอบ';
            document.querySelector('#when').value='2099-01-01T12:00';
            click('#sheet-body .cta');
            check(document.querySelector('#sheet-body').textContent.includes('นัดทดสอบ'), 'Reminder save');
            Array.from(document.querySelectorAll('#sheet-body button')).find(b=>b.textContent==='ยกเลิกนัดนี้').click();
            check(!document.querySelector('#sheet-body').textContent.includes('นัดทดสอบ'), 'Reminder cancel');
        }
        click('#close');
    }
    click('[data-tool="2"]');
    click('#sheet-body .cta');
    check(document.querySelector('#sheet-title').textContent.includes('คนในบ้าน'), 'Trusted contact handoff');
    document.title='HOUSE_SMOKE_PASS';
} catch (error) {
    document.title='HOUSE_SMOKE_FAIL '+error.message;
}
