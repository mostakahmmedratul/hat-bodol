// Optional automated browser check for the local Hat-bodol application.
// Set NODE_PATH if using an existing Playwright installation. Dev only.
const { chromium } = require('playwright');
const assert = require('node:assert/strict');
const path = require('node:path');
(async () => {
  if (process.argv[2] !== '--disposable') throw new Error('Use --disposable with a local disposable DB only.');
  const base = process.argv[3] || 'http://127.0.0.1:8080';
  assert.ok(['127.0.0.1','localhost','[::1]'].includes(new URL(base).hostname));
  const browser = await chromium.launch({headless:true, executablePath: process.env.CHROMIUM_PATH || undefined, args:['--no-sandbox']});
  const ctx = await browser.newContext({ viewport: {width: 1365,height:900} });
  const page = await ctx.newPage();
  const errors=[];
  page.on('pageerror', e=>errors.push(e.message));
  const email='ui-'+Date.now()+'@example.invalid', pass='UI-Smoke-Example-123!';
  try {
    await page.goto(base+'/register',{waitUntil:'domcontentloaded',timeout:90000});
    await page.getByText('Make a new connection.').waitFor({timeout:90000});
    await page.getByLabel('Display name').fill('Browser test');
    await page.getByLabel('Email').fill(email);
    await page.getByLabel('General location').fill('Dhaka');
    await page.getByLabel('Password',{exact:true}).fill(pass);
    await page.getByRole('button',{name:'Create account'}).click();
    await page.waitForURL('**/login',{timeout:25000});
    await page.locator('input[name=username]').fill(email);
    await page.locator('input[name=password]').fill(pass);
    await page.getByRole('button',{name:'Log in'}).click();
    await page.getByText('Find your next favourite.').waitFor({timeout:30000});
    assert.equal(await page.getByRole('button',{name:'My items'}).count(),1);
    console.log('PASS: browser registration, login, marketplace navigation');
    await page.screenshot({path:process.env.HATBODOL_DESKTOP_SCREENSHOT || '/tmp/hatbodol-desktop.png',fullPage:true});
    await page.getByRole('button',{name:'My items'}).click();
    await page.getByText('Manage your available, reserved and exchanged products.').waitFor();
    await page.getByRole('button',{name:'List an item'}).click();
    await page.locator('vaadin-dialog[opened]').waitFor({state:'attached'});
    await page.getByLabel('Title',{exact:true}).waitFor({timeout:30000});
    await page.screenshot({path:'/tmp/hatbodol-listing-editor.png',fullPage:true});
    console.log('PASS: listing editor opens from My items');
    await page.getByRole('button',{name:'Close',exact:true}).click();
    await page.setViewportSize({width:390,height:844});
    await page.getByRole('button',{name:'Marketplace',exact:true}).click();
    await page.getByText('Find your next favourite.').waitFor();
    const overflow=await page.evaluate(()=>document.documentElement.scrollWidth > window.innerWidth+2);
    assert.equal(overflow,false,'mobile viewport has horizontal overflow');
    await page.screenshot({path:process.env.HATBODOL_MOBILE_SCREENSHOT || '/tmp/hatbodol-mobile.png',fullPage:true});
    console.log('PASS: mobile layout fits viewport');
    if(errors.length) console.log('Browser page errors:',errors);
  } catch (e) { await page.screenshot({path:'/tmp/hatbodol-browser-failure.png',fullPage:true}).catch(()=>{}); throw e; } finally {await browser.close();}
})().catch(e=>{console.error(e);process.exit(1);});
