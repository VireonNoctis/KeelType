import { useMemo, useState } from "react";
import type { CSSProperties } from "react";
import tokens from "../../../design/tokens/tokens.json";

type Layout = "QWERTY" | "QWERTZ" | "AZERTY";
type Device = "Phone" | "Tablet" | "Foldable";
const layouts: Record<Layout,string[][]> = {
  QWERTY: ["qwertyuiop","asdfghjkl","zxcvbnm"].map(row=>row.split("")),
  QWERTZ: ["qwertzuiop","asdfghjkl","yxcvbnm"].map(row=>row.split("")),
  AZERTY: ["azertyuiop","qsdfghjklm","wxcvbn"].map(row=>row.split(""))
};
const panels = ["Keyboard","Components","Motion","Tokens"] as const;
type Panel = typeof panels[number];

function Key({children,wide=false,muted=false,onClick}:{children:string;wide?:boolean;muted?:boolean;onClick?:()=>void}) {
  return <button className={`key ${wide?"key-wide":""} ${muted?"key-muted":""}`} onClick={onClick} type="button">{children}</button>;
}
function KeyboardPreview({layout,device}:{layout:Layout;device:Device}) {
  const [pressed,setPressed]=useState("");
  const [shift,setShift]=useState(false);
  const rows=layouts[layout];
  const type=(value:string)=>setPressed(v=>v+value);
  return <section className={`keyboard-frame device-${device.toLowerCase()}`} aria-label={`${device} keyboard preview`}>
    <div className="preview-status"><span>09:41</span><span>•••　◒　▰</span></div>
    <div className="preview-editor"><span className="editor-label">SYNTHETIC PREVIEW</span><p>{pressed || "Your words, in your own rhythm."}<span className="cursor" /></p></div>
    <div className="keyboard">
      <div className="candidate-row"><button type="button" onClick={()=>setPressed("")}>↶</button><span>{pressed ? "suggestion" : "the"}</span><span>{pressed ? "suggestions" : "you"}</span><span>{pressed ? "suggested" : "and"}</span><button type="button" aria-label="More candidates">•••</button></div>
      {rows.map((row,index)=><div className="key-row" key={row.join("")}>{index===2&&<Key muted onClick={()=>setShift(v=>!v)}>⇧</Key>}{row.map(letter=><Key key={letter} onClick={()=>type(shift?letter.toUpperCase():letter)}>{shift?letter.toUpperCase():letter}</Key>)}{index===2&&<Key muted onClick={()=>setPressed(v=>v.slice(0,-1))}>⌫</Key>}</div>)}
      <div className="key-row bottom-row"><Key muted>?123</Key><Key muted>,</Key><Key wide onClick={()=>type(" ")}>English (US)</Key><Key muted>.</Key><Key muted onClick={()=>type("↵")}>↵</Key></div>
    </div>
  </section>;
}
export default function App() {
  const [panel,setPanel]=useState<Panel>("Keyboard");
  const [layout,setLayout]=useState<Layout>("QWERTY");
  const [device,setDevice]=useState<Device>("Phone");
  const [reduced,setReduced]=useState(false);
  const [rtl,setRtl]=useState(false);
  const [accent,setAccent]=useState(false);
  const tokenGroups=useMemo(()=>Object.entries(tokens.color),[]);
  return <main className={`app-shell ${reduced?"reduced-motion":""} ${rtl?"rtl":""} ${accent?"accent-preview":""}`}>
    <aside className="rail"><div className="brand-mark">K<span>.</span></div><div className="rail-caption">DESIGN<br/>SYSTEM</div><div className="rail-bottom">KT / 01</div></aside>
    <section className="workspace">
      <header className="topbar"><div><p className="eyebrow">KEELTYPE / VISUAL SYSTEM</p><h1>Workbench<span>01</span></h1></div><div className="top-meta"><span className="status-dot"/>LOCAL PREVIEW <span className="version">v0.1</span></div></header>
      <nav className="tabs" aria-label="Workbench sections">{panels.map(item=><button type="button" key={item} className={panel===item?"active":""} onClick={()=>setPanel(item)}>{item}</button>)}</nav>
      {panel==="Keyboard"&&<div className="studio-grid"><section className="control-panel"><p className="eyebrow">01 / INPUT SURFACE</p><h2>Keyboard studio</h2><p className="muted">Tune layout and proportions using synthetic preview text. No editor or clipboard connection exists.</p><label>Layout<select value={layout} onChange={e=>setLayout(e.target.value as Layout)}>{Object.keys(layouts).map(x=><option key={x}>{x}</option>)}</select></label><label>Device preview<select value={device} onChange={e=>setDevice(e.target.value as Device)}>{["Phone","Tablet","Foldable"].map(x=><option key={x}>{x}</option>)}</select></label><div className="switch-list"><label className="switch"><input type="checkbox" checked={rtl} onChange={e=>setRtl(e.target.checked)}/> RTL preview</label><label className="switch"><input type="checkbox" checked={reduced} onChange={e=>setReduced(e.target.checked)}/> Reduced motion</label></div><button className="secondary-button" onClick={()=>setAccent(v=>!v)} type="button">Toggle focus preview</button></section><div className="preview-area"><div className="preview-heading"><span>LIVE PREVIEW</span><span>{device.toUpperCase()} / {layout}</span></div><KeyboardPreview layout={layout} device={device}/><p className="preview-note">Interactive prototype · not a production IME</p></div></div>}
      {panel==="Components"&&<section className="gallery"><div className="section-heading"><div><p className="eyebrow">02 / COMPONENT INVENTORY</p><h2>Native-first components</h2></div><span>STATE EXPLORATION</span></div><div className="component-grid"><article><small>KEY / DEFAULT</small><div className="sample-key">A</div><p>Character key</p></article><article><small>KEY / PRESSED</small><div className="sample-key pressed">⇧</div><p>Action key</p></article><article><small>CANDIDATES</small><div className="candidate-sample"><b>hello</b><span>help</span><span>held</span></div><p>Candidate strip</p></article><article><small>TOOLBAR</small><div className="toolbar-sample"><span>⌕</span><span>▦</span><span>⚙</span><span>•••</span></div><p>Tool controls</p></article><article><small>FOCUS / VISIBLE</small><button className="focus-sample">Focused control</button><p>Focus treatment</p></article><article><small>DISABLED</small><button className="focus-sample" disabled>Unavailable</button><p>Disabled state</p></article></div></section>}
      {panel==="Motion"&&<section className="gallery"><div className="section-heading"><div><p className="eyebrow">03 / MOTION LANGUAGE</p><h2>Motion with a purpose</h2></div><span>REDUCED MOTION READY</span></div><div className="motion-grid">{Object.entries({"Key acknowledgement":80,"Candidate refresh":110,"Control response":120,"Panel transition":160,"Screen transition":200}).map(([name,duration])=><article key={name}><small>{name.toUpperCase()}</small><div className="motion-track"><span className={reduced?"motion-dot still":"motion-dot"} style={{"--duration":`${duration}ms`} as CSSProperties}/></div><p>{duration} ms</p></article>)}</div><button className="secondary-button" onClick={()=>setReduced(v=>!v)} type="button">{reduced?"Enable motion preview":"Reduce motion"}</button></section>}
      {panel==="Tokens"&&<section className="gallery"><div className="section-heading"><div><p className="eyebrow">04 / FOUNDATIONS</p><h2>Semantic colour tokens</h2></div><span>SOURCE: DESIGN/TOKENS</span></div><div className="token-grid">{tokenGroups.map(([name,value])=><article key={name}><span className="swatch" style={{background:value}}/><div><b>{name}</b><small>{value}</small></div></article>)}</div></section>}
      <footer><span>KEELTYPE / DESIGN ENGINEERING</span><span>PREVIEW DATA ONLY · NO NETWORK CALLS</span></footer>
    </section>
  </main>;
}
