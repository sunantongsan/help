'use strict';
const VillageView=(()=>{
 let active=null;
 function stop(){if(active){active.destroy();active=null}}
 function mount(canvas,scene,pet){
    stop();
    const gl=canvas.getContext('webgl',{antialias:true,alpha:false});
    if(!gl)return false;
    const buffers=[],shaders=[];
    const program=gl.createProgram();
    let frame=0,dead=false,start=performance.now(),yaw=-.55,lastX=null,zoom=1,vertexBuffer=null;
    function destroy(){
        dead=true;cancelAnimationFrame(frame);
        document.removeEventListener('visibilitychange',wake);
        for(const b of buffers)gl.deleteBuffer(b);
        for(const s of shaders)gl.deleteShader(s);
        gl.deleteProgram(program);
        const ext=gl.getExtension('WEBGL_lose_context');if(ext)ext.loseContext();
    }
    function wake(){cancelAnimationFrame(frame);if(!dead&&!document.hidden)draw(performance.now())}
    function draw(now){
        if(dead||document.hidden)return;
        const ratio=Math.min(window.devicePixelRatio||1,1.65);
        const w=Math.max(1,Math.round(canvas.clientWidth*ratio)),h=Math.max(1,Math.round(canvas.clientHeight*ratio));
        if(canvas.width!==w||canvas.height!==h){canvas.width=w;canvas.height=h}
        gl.viewport(0,0,w,h);gl.clearColor(...(scene===9?[.31,.29,.49]:scene===11?[.68,.86,.89]:scene===13?[.62,.78,.76]:[.88,.83,.69]),1);gl.clear(gl.COLOR_BUFFER_BIT|gl.DEPTH_BUFFER_BIT);
        gl.uniform1f(gl.getUniformLocation(program,'aspect'),w/h);
        gl.uniform1f(gl.getUniformLocation(program,'yaw'),yaw);
        gl.uniform1f(gl.getUniformLocation(program,'zoom'),zoom);
        gl.uniform1f(gl.getUniformLocation(program,'time'),matchMedia('(prefers-reduced-motion: reduce)').matches?0:(now-start)/1000);
        gl.drawArrays(gl.TRIANGLES,0,vertexBuffer.byteLength/16);
        frame=requestAnimationFrame(draw);
    }
    try{
        for(const [ext,type] of [['vert',gl.VERTEX_SHADER],['frag',gl.FRAGMENT_SHADER]]){
            const shader=gl.createShader(type);shaders.push(shader);
            gl.shaderSource(shader,window.House?House.shader(ext):VILLAGE_SHADERS[ext]);gl.compileShader(shader);
            if(!gl.getShaderParameter(shader,gl.COMPILE_STATUS))throw Error(gl.getShaderInfoLog(shader));
            gl.attachShader(program,shader);
        }
        gl.linkProgram(program);if(!gl.getProgramParameter(program,gl.LINK_STATUS))throw Error('link');
        gl.useProgram(program);gl.enable(gl.DEPTH_TEST);
        const chunks=['world'+scene,'pet'+pet].map(k=>Uint8Array.from(atob(window.House?House.mesh(k):VILLAGE_MESH[k]),c=>c.charCodeAt(0)));
        vertexBuffer=new Uint8Array(chunks[0].length+chunks[1].length);vertexBuffer.set(chunks[0]);vertexBuffer.set(chunks[1],chunks[0].length);
        if(!chunks[0].length||!chunks[1].length)throw Error('mesh');
        const buffer=gl.createBuffer();buffers.push(buffer);gl.bindBuffer(gl.ARRAY_BUFFER,buffer);gl.bufferData(gl.ARRAY_BUFFER,vertexBuffer,gl.STATIC_DRAW);
        for(const [name,n,type,offset] of [['point',3,gl.SHORT,0],['pivot',3,gl.SHORT,6],['ink',4,gl.UNSIGNED_BYTE,12]]){
            const loc=gl.getAttribLocation(program,name);gl.enableVertexAttribArray(loc);gl.vertexAttribPointer(loc,n,type,false,16,offset)
        }
        canvas.onpointerdown=e=>{lastX=e.clientX;canvas.setPointerCapture(e.pointerId)};
        canvas.onpointermove=e=>{if(lastX===null)return;yaw+=(lastX-e.clientX)*.008;lastX=e.clientX};
        canvas.onpointerup=canvas.onpointercancel=()=>{lastX=null};
        canvas.onkeydown=e=>{if(e.key==='ArrowLeft'||e.key==='ArrowRight'){yaw+=e.key==='ArrowLeft'?-.2:.2;e.preventDefault()}};
        active={destroy,turn:dx=>yaw+=dx};document.addEventListener('visibilitychange',wake);wake();return true;
    }catch(e){destroy();return false}
 }
 return {mount,stop,turn:dx=>active?.turn(dx)};
})();
