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
    click('[data-page="dress"]');
    check(document.querySelectorAll('[data-choice="pets"]').length === 6, 'Pet count');
    check(document.querySelectorAll('[data-choice="scenes"]').length === 9, 'Scene count');
    click('[data-choice="pets"][data-id="2"]');
    click('[data-choice="scenes"][data-id="7"]');
    check(localStorage.getItem('pet') === '2' && localStorage.getItem('scene') === '7', 'Selection persistence');
    click('#full-art');
    check(document.querySelector('#sheet').open && document.querySelector('#sheet-body img'), 'Full scene preview');
    click('#close');
    click('[data-page="tools"]');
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
