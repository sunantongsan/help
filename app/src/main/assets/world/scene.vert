attribute vec3 point;
attribute vec3 pivot;
attribute vec4 ink;
uniform float time;
uniform float aspect;
uniform float yaw;
uniform float zoom;
varying mediump vec3 color;
void main() {
    vec3 p=point/64.0;
    vec3 o=pivot/64.0;
    float m=ink.a;
    if(m==2.0){
        vec2 q=p.xy-o.xy;
        float a=time*1.8;
        p.xy=o.xy+vec2(cos(a)*q.x-sin(a)*q.y,sin(a)*q.x+cos(a)*q.y);
    }
    if(m==1.0||m==2.0){p.x-=sin(time*.38)*.72;p.y+=.012*sin(time*6.0);}
    if(m==3.0){float f=fract(time*.42+o.x*.45);p.x+=.7*f-sin(time*.38)*.72;p.y+=.21*f;}
    if(m==4.0){p.x+=(p.y-o.y)*.105*sin(time*1.8+o.x);p.y-=.04*(p.y-o.y)*sin(time*1.8+o.x);}
    if(m==5.0)p.y+=.58*abs(sin(time*2.5));
    if(m==6.0)p.y=o.y+(p.y-o.y)*(1.0+.023*sin(time*2.1));
    float radius=max(5.3,3.08/max(aspect,.36))*zoom;
    vec3 aim=vec3(0.,.94,0.);
    vec3 eye=aim+vec3(sin(yaw)*radius,radius*.36,cos(yaw)*radius);
    vec3 f=normalize(aim-eye);
    vec3 r=normalize(cross(f,vec3(0.,1.,0.)));
    vec3 u=cross(r,f);
    vec3 rel=p-eye;
    float d=dot(rel,f);
    gl_Position=vec4(dot(rel,r)*2.16/aspect,dot(rel,u)*2.16,1.00334*d-.20033,d);
    color=mix(ink.rgb/255.,vec3(.83,.77,.61),smoothstep(8.,30.,d)*.48);
}
