// Exportación documental con Chrome aislado. No utiliza servicios de la aplicación.
const fs=require('fs'),path=require('path');
const { chromium }=require(process.env.PLAYWRIGHT_MODULE || 'playwright');
(async()=>{
 const browser=await chromium.launch({channel:'chrome',headless:true,args:['--no-first-run','--disable-background-networking']});
 const page=await browser.newPage({viewport:{width:1600,height:1000},deviceScaleFactor:Number(process.env.DIAGRAM_SCALE||3)});
 await page.setContent('<html><head><meta charset="utf-8"></head><body style="margin:0;background:white"><div id="diagram" style="display:inline-block;padding:30px;background:white"></div></body></html>');
 await page.addScriptTag({path:process.env.MERMAID_BUNDLE || (()=>{throw new Error('Define MERMAID_BUNDLE con la ruta al paquete local de Mermaid 11.17.2');})()});
 await page.evaluate(()=>mermaid.initialize({startOnLoad:false,securityLevel:'strict',maxEdges:600,maxTextSize:200000,theme:'base',themeVariables:{background:'#ffffff',fontFamily:'Arial, Helvetica, sans-serif',fontSize:'18px',primaryColor:'#ffffff',primaryTextColor:'#17202a',primaryBorderColor:'#44556a',lineColor:'#556577',secondaryColor:'#f1f4f8',tertiaryColor:'#ffffff',clusterBkg:'#ffffff',clusterBorder:'#98a4b3',edgeLabelBackground:'#ffffff'},flowchart:{htmlLabels:false,useMaxWidth:false,curve:'linear',nodeSpacing:28,rankSpacing:32,padding:10,wrappingWidth:240,subGraphTitleMargin:{top:8,bottom:24}},class:{useMaxWidth:false,hideEmptyMembersBox:true},er:{useMaxWidth:false,layoutDirection:'LR',entityPadding:12,minEntityWidth:140,fontSize:16,nodeSpacing:35,rankSpacing:30,entityPadding:6,diagramPadding:15}}));
 const out=process.argv[2];fs.mkdirSync(out,{recursive:true});
 const results=[];
 for(const filename of process.argv.slice(3)){
  try{
   const code=fs.readFileSync(filename,'utf8');
   await page.setViewportSize({width:1600,height:1000});
   const res=await page.evaluate(async(code)=>{const {svg}=await mermaid.render('figure',code);const box=document.getElementById('diagram');box.innerHTML=svg;const el=box.querySelector('svg');el.style.maxWidth='none';el.querySelectorAll('.edgeLabel .label rect').forEach(r=>{r.style.fill='#ffffff';r.style.opacity='1';});const vb=el.viewBox.baseVal;el.setAttribute('width',Math.ceil(vb.width));el.setAttribute('height',Math.ceil(vb.height));return {svg:el.outerHTML,width:Math.ceil(vb.width),height:Math.ceil(vb.height)};},code);
   const base=path.basename(filename,'.mmd');fs.writeFileSync(path.join(out,base+'.svg'),res.svg);
   await page.locator('#diagram').screenshot({path:path.join(out,base+'.png'),timeout:60000});
   results.push({file:base,width:res.width+60,height:res.height+60,pngWidth:(res.width+60)*Number(process.env.DIAGRAM_SCALE||3),pngHeight:(res.height+60)*Number(process.env.DIAGRAM_SCALE||3)});console.log(JSON.stringify(results.at(-1)));
  }catch(e){results.push({file:filename,error:e.message});console.log(JSON.stringify(results.at(-1)));}
 }
 fs.writeFileSync(path.join(out,'ultima-renderizacion.json'),JSON.stringify(results,null,2));await browser.close();
})();
