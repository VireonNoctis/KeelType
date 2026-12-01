import { lazy, Suspense, useMemo, useState } from "react";
import tokens from "../../../design/tokens/tokens.json";
import motion from "../../../design/motion/motion.json";

type Layout = "QWERTY" | "QWERTZ" | "AZERTY";
type Device = "Phone" | "Tablet" | "Foldable";
type Panel = "Keyboard" | "Components" | "Motion" | "Tokens";

const ThreeKeyScene = lazy(() => import("./ThreeKeyScene"));

const layouts: Record<Layout, string[][]> = {
  QWERTY: ["qwertyuiop", "asdfghjkl", "zxcvbnm"].map((row) => row.split("")),
  QWERTZ: ["qwertzuiop", "asdfghjkl", "yxcvbnm"].map((row) => row.split("")),
  AZERTY: ["azertyuiop", "qsdfghjklm", "wxcvbn"].map((row) => row.split("")),
};

const symbolRows = ["1234567890", "@#$%&-+()", "*/:;!?"].map((row) => row.split(""));
const panels: Panel[] = ["Keyboard", "Components", "Motion", "Tokens"];
const deviceWidths: Record<Device, string> = {
  Phone: "max-w-[390px]",
  Tablet: "max-w-[590px]",
  Foldable: "max-w-[480px]",
};
const colors: Record<string, string> = {
  canvas: "bg-canvas",
  surface: "bg-surface",
  surfaceRaised: "bg-surface-raised",
  key: "bg-key",
  keyMuted: "bg-key-muted",
  ink: "bg-ink",
  inkMuted: "bg-ink-muted",
  inkDisabled: "bg-ink-disabled",
  line: "bg-line",
  focus: "bg-focus",
  selection: "bg-selection",
  success: "bg-success",
  warning: "bg-warning",
  danger: "bg-danger",
  inverse: "bg-inverse",
  inverseInk: "bg-inverse-ink",
};

function KeyButton({
  children,
  wide = false,
  muted = false,
  label,
  onPress,
}: {
  children: string;
  wide?: boolean;
  muted?: boolean;
  label?: string;
  onPress?: () => void;
}) {
  const shape = wide ? "flex-[4]" : "flex-1";
  const surface = muted ? "bg-key-muted text-ink" : "bg-key text-ink";
  return (
    <button
      aria-label={label}
      className={`min-w-0 ${shape} h-key-height rounded-key-radius ${surface} px-1 text-[17px] shadow-[0_1px_0_#b8beb8] transition-[transform,background-color] duration-[80ms] active:translate-y-px active:bg-selection focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-focus motion-reduce:transition-none`}
      onClick={onPress}
      type="button"
    >
      {children}
    </button>
  );
}

function KeyboardPreview({ layout, device, rtl, showFocus }: { layout: Layout; device: Device; rtl: boolean; showFocus: boolean }) {
  const [text, setText] = useState("");
  const [shift, setShift] = useState(false);
  const [symbols, setSymbols] = useState(false);
  const [showCandidates, setShowCandidates] = useState(false);
  const rows = symbols ? symbolRows : layouts[layout];
  const candidates = text.length > 0
    ? [text, `${text}s`, `${text}ing`]
    : ["the", "you", "and"];

  const type = (value: string) => {
    setText((current) => (current + value).slice(0, 120));
  };

  const typeCharacter = (character: string) => {
    type(shift ? character.toUpperCase() : character);
    if (shift) setShift(false);
  };

  return (
    <section
      aria-label={`${device} keyboard preview`}
      className={`mx-auto w-full ${deviceWidths[device]} overflow-hidden rounded-[26px] border border-line bg-surface shadow-[0_18px_48px_rgba(21,23,21,0.12)] ${showFocus ? "ring-2 ring-focus/40" : ""}`}
      dir={rtl ? "rtl" : "ltr"}
    >
      <div className="flex items-center justify-between px-5 py-3 text-[10px] text-ink-muted">
        <span>09:41</span>
        <span aria-hidden="true">•••　◒　▰</span>
      </div>
      <div className="h-40 px-5 pb-5 pt-4">
        <span className="font-mono text-[9px] tracking-[0.12em] text-ink-muted">SYNTHETIC PREVIEW</span>
        <p aria-live="polite" className="mt-6 min-h-8 text-lg leading-relaxed text-ink">
          {text || "Your words, in your own rhythm."}
          <span aria-hidden="true" className="ml-1 inline-block h-5 w-px animate-candidate-refresh bg-ink align-middle motion-reduce:animate-none" />
        </p>
      </div>
      <div className="bg-[#e7e9e6] px-2 pb-3 pt-2">
        <div className="flex h-9 items-center justify-between px-1 text-xs text-[#515852]">
          <button
            aria-label="Clear preview text"
            className="rounded px-2 py-1 hover:bg-white/60 focus-visible:outline-2 focus-visible:outline-focus"
            onClick={() => setText("")}
            type="button"
          >
            ↶
          </button>
          {candidates.map((candidate) => (
            <button
              className="rounded px-2 py-1 hover:bg-white/60 focus-visible:outline-2 focus-visible:outline-focus"
              key={candidate}
              onClick={() => setText(candidate)}
              type="button"
            >
              {candidate}
            </button>
          ))}
          <button
            aria-expanded={showCandidates}
            aria-label="Show more suggestions"
            className="rounded px-2 py-1 hover:bg-white/60 focus-visible:outline-2 focus-visible:outline-focus"
            onClick={() => setShowCandidates((value) => !value)}
            type="button"
          >
            •••
          </button>
        </div>
        {showCandidates && (
          <div className="mb-2 flex flex-wrap gap-2 rounded-lg bg-white/70 p-2 text-xs">
            {["there", "their", "they", "then"].map((item) => (
              <button
                className="rounded border border-line bg-surface px-2 py-1 text-ink-muted hover:text-ink"
                key={item}
                onClick={() => setText(item)}
                type="button"
              >
                {item}
              </button>
            ))}
          </div>
        )}
        {rows.map((row, index) => (
          <div className="my-1.5 flex justify-center gap-key-gap" key={row.join("")}>
            {index === 2 && (
              <KeyButton
                label={symbols ? "Switch to letters" : "Shift"}
                muted
                onPress={() => symbols ? setSymbols(false) : setShift((value) => !value)}
              >
                {symbols ? "ABC" : shift ? "⇧" : "⇧"}
              </KeyButton>
            )}
            {row.map((character) => (
              <KeyButton key={character} onPress={() => typeCharacter(character)}>
                {shift && !symbols ? character.toUpperCase() : character}
              </KeyButton>
            ))}
            {index === 2 && (
              <KeyButton label="Backspace" muted onPress={() => setText((value) => value.slice(0, -1))}>
                ⌫
              </KeyButton>
            )}
          </div>
        ))}
        <div className="my-1.5 flex justify-center gap-key-gap">
          <KeyButton label={symbols ? "Switch to letters" : "Symbols"} muted onPress={() => setSymbols((value) => !value)}>
            {symbols ? "ABC" : "?123"}
          </KeyButton>
          <KeyButton label="Comma" muted onPress={() => type(",")}>,</KeyButton>
          <KeyButton wide onPress={() => type(" ")}>English (US)</KeyButton>
          <KeyButton label="Period" muted onPress={() => type(".")}>.</KeyButton>
          <KeyButton label="Enter" muted onPress={() => type("\n")}>↵</KeyButton>
        </div>
      </div>
    </section>
  );
}

function FieldSelect<T extends string>({
  label,
  value,
  options,
  onChange,
}: {
  label: string;
  value: T;
  options: readonly T[];
  onChange: (value: T) => void;
}) {
  return (
    <label className="grid gap-2 text-xs font-medium text-ink">
      {label}
      <select
        className="w-full rounded-medium border border-line bg-surface px-3 py-3 text-sm text-ink outline-none focus-visible:border-focus focus-visible:ring-2 focus-visible:ring-focus/25"
        onChange={(event) => onChange(event.target.value as T)}
        value={value}
      >
        {options.map((option) => <option key={option} value={option}>{option}</option>)}
      </select>
    </label>
  );
}

function Toggle({ checked, onChange, children }: { checked: boolean; onChange: (checked: boolean) => void; children: string }) {
  return (
    <label className="flex cursor-pointer items-center gap-3 text-sm text-ink-muted">
      <input
        checked={checked}
        className="size-4 accent-ink focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-focus"
        onChange={(event) => onChange(event.target.checked)}
        type="checkbox"
      />
      {children}
    </label>
  );
}

export default function App() {
  const [panel, setPanel] = useState<Panel>("Keyboard");
  const [layout, setLayout] = useState<Layout>("QWERTY");
  const [device, setDevice] = useState<Device>("Phone");
  const [reducedMotion, setReducedMotion] = useState(false);
  const [rtl, setRtl] = useState(false);
  const [showFocus, setShowFocus] = useState(false);

  const tokenGroups = useMemo(() => Object.entries(tokens.color), []);

  const motionRows = [
    { label: "Key acknowledgement", duration: motion.duration.keyPress, animation: "animate-key-ack" },
    { label: "Candidate refresh", duration: motion.duration.candidate, animation: "animate-candidate-refresh" },
    { label: "Control response", duration: motion.duration.control, animation: "animate-control-response" },
    { label: "Panel transition", duration: motion.duration.panel, animation: "animate-panel-transition" },
    { label: "Screen transition", duration: motion.duration.screen, animation: "animate-screen-transition" },
  ];

  return (
    <main className="min-h-screen bg-canvas font-sans text-ink">
      <div className="grid min-h-screen grid-cols-[52px_minmax(0,1fr)] lg:grid-cols-[76px_minmax(0,1fr)]">
        <aside aria-label="KeelType workbench" className="relative flex flex-col items-center bg-ink px-2 py-5 text-inverse-ink">
          <div aria-label="KeelType" className="text-[27px] font-semibold tracking-[-0.09em]">K<span className="text-ink-disabled">.</span></div>
          <div className="mt-7 font-mono text-[8px] leading-relaxed tracking-[0.16em] text-[#aab1aa]">DESIGN<br />SYSTEM</div>
          <div className="absolute bottom-5 font-mono text-[9px] text-[#8b918c]">KT / 01</div>
        </aside>

        <section className="mx-auto flex min-h-screen w-full max-w-[1600px] flex-col px-4 pb-5 pt-6 sm:px-7 lg:px-14 lg:pt-9">
          <header className="flex items-center justify-between gap-4">
            <div>
              <p className="mb-2 font-mono text-[9px] tracking-[0.15em] text-ink-muted">KEELTYPE / VISUAL SYSTEM</p>
              <h1 className="text-2xl font-semibold tracking-[-0.045em] sm:text-[30px]">Workbench<span className="ml-2 font-mono text-xs font-normal text-ink-muted">01</span></h1>
            </div>
            <div className="flex items-center gap-2 font-mono text-[9px] tracking-[0.12em] text-ink-muted sm:gap-3 sm:text-[10px]">
              <span aria-hidden="true" className="size-1.5 rounded-full bg-success" />
              LOCAL PREVIEW
              <span className="border border-line px-2 py-1.5">v0.2</span>
            </div>
          </header>

          <nav aria-label="Workbench sections" className="mt-8 flex gap-5 border-b border-line sm:gap-7" role="tablist">
            {panels.map((item) => (
              <button
                aria-controls="workbench-panel"
                aria-selected={panel === item}
                className={`border-b-2 pb-3 text-xs transition-colors focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-focus motion-reduce:transition-none sm:text-sm ${panel === item ? "border-ink font-medium text-ink" : "border-transparent text-ink-muted hover:text-ink"}`}
                id={`tab-${item.toLowerCase()}`}
                key={item}
                onClick={() => setPanel(item)}
                role="tab"
                type="button"
              >
                {item}
              </button>
            ))}
          </nav>

          <div aria-labelledby={`tab-${panel.toLowerCase()}`} className="flex-1" id="workbench-panel" role="tabpanel">
            {panel === "Keyboard" && (
              <div className="grid items-start gap-8 py-8 lg:grid-cols-[minmax(230px,290px)_minmax(0,1fr)] lg:gap-14">
                <section className="space-y-5">
                  <div>
                    <p className="mb-2 font-mono text-[9px] tracking-[0.15em] text-ink-muted">01 / INPUT SURFACE</p>
                    <h2 className="text-xl font-semibold tracking-[-0.035em]">Keyboard studio</h2>
                    <p className="mt-3 max-w-[290px] text-sm leading-relaxed text-ink-muted">
                      Explore layout and form-factor prototypes. Preview input stays synthetic and local to this page.
                    </p>
                  </div>
                  <FieldSelect label="Keyboard layout" value={layout} options={["QWERTY", "QWERTZ", "AZERTY"]} onChange={setLayout} />
                  <FieldSelect label="Device preview" value={device} options={["Phone", "Tablet", "Foldable"]} onChange={setDevice} />
                  <div className="space-y-4 border-t border-line pt-5">
                    <Toggle checked={rtl} onChange={setRtl}>Right-to-left preview</Toggle>
                    <Toggle checked={reducedMotion} onChange={setReducedMotion}>Reduced motion</Toggle>
                  </div>
                  <button
                    className={`rounded-medium border px-3 py-2.5 text-xs transition-colors focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-focus motion-reduce:transition-none ${showFocus ? "border-focus bg-selection ring-2 ring-focus/30" : "border-line hover:bg-surface-raised"}`}
                    onClick={() => setShowFocus((value) => !value)}
                    type="button"
                  >
                    {showFocus ? "Hide focus treatment" : "Preview focus treatment"}
                  </button>
                </section>

                <div className="min-w-0 space-y-4 rounded-large border border-line bg-surface-raised p-3 sm:p-5">
                  <div className="flex items-center justify-between gap-3 px-1 font-mono text-[9px] tracking-[0.12em] text-ink-muted">
                    <span>LIVE PREVIEW</span>
                    <span>{device.toUpperCase()} / {layout}</span>
                  </div>
                  <div className="relative h-36 overflow-hidden rounded-medium border border-line bg-[#e6e8e4] sm:h-44">
                    <Suspense fallback={<div aria-hidden="true" className="h-full w-full animate-candidate-refresh bg-surface-raised motion-reduce:animate-none" />}>
                      <ThreeKeyScene reducedMotion={reducedMotion} />
                    </Suspense>
                    <span className="absolute bottom-3 left-4 font-mono text-[8px] tracking-[0.14em] text-ink-muted">KEY GEOMETRY / 3D STUDY</span>
                  </div>
                  <div className="rounded-medium bg-[#e9eae7] p-2 sm:p-3">
                    <KeyboardPreview device={device} layout={layout} rtl={rtl} showFocus={showFocus} />
                  </div>
                  <div className="flex items-center justify-between gap-3 px-1 text-[10px] text-ink-muted">
                    <span>Interactive prototype · not a production IME</span>
                    <span className="font-mono">PREVIEW ONLY</span>
                  </div>
                </div>
              </div>
            )}

            {panel === "Components" && (
              <section className="py-8">
                <div className="mb-6 flex items-end justify-between gap-4">
                  <div>
                    <p className="mb-2 font-mono text-[9px] tracking-[0.15em] text-ink-muted">02 / COMPONENT INVENTORY</p>
                    <h2 className="text-xl font-semibold tracking-[-0.035em]">Native-first components</h2>
                  </div>
                  <span className="font-mono text-[9px] tracking-[0.12em] text-ink-muted">STATE EXPLORATION</span>
                </div>
                <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-3">
                  <article className="min-h-36 rounded-medium border border-line bg-surface p-4">
                    <p className="font-mono text-[9px] tracking-[0.12em] text-ink-muted">KEY / DEFAULT</p>
                    <div className="mt-4 grid size-12 place-items-center rounded-key-radius border border-line bg-key text-lg shadow-[0_2px_0_#cbd0ca]">A</div>
                    <p className="mt-4 text-xs text-ink-muted">Character key</p>
                  </article>
                  <article className="min-h-36 rounded-medium border border-line bg-surface p-4">
                    <p className="font-mono text-[9px] tracking-[0.12em] text-ink-muted">KEY / PRESSED</p>
                    <div className="mt-4 grid size-12 place-items-center rounded-key-radius border border-line bg-selection text-lg shadow-[0_1px_0_#cbd0ca]">⇧</div>
                    <p className="mt-4 text-xs text-ink-muted">Action key</p>
                  </article>
                  <article className="min-h-36 rounded-medium border border-line bg-surface p-4">
                    <p className="font-mono text-[9px] tracking-[0.12em] text-ink-muted">CANDIDATES</p>
                    <div className="mt-5 flex gap-4 text-sm"><b className="border-b border-ink pb-1">hello</b><span className="text-ink-muted">help</span><span className="text-ink-muted">held</span></div>
                    <p className="mt-4 text-xs text-ink-muted">Candidate strip</p>
                  </article>
                  <article className="min-h-36 rounded-medium border border-line bg-surface p-4">
                    <p className="font-mono text-[9px] tracking-[0.12em] text-ink-muted">TOOLBAR</p>
                    <div className="mt-4 flex gap-5 text-xl text-ink"><span>⌕</span><span>▦</span><span>⚙</span><span>•••</span></div>
                    <p className="mt-4 text-xs text-ink-muted">Tool controls</p>
                  </article>
                  <article className="min-h-36 rounded-medium border border-line bg-surface p-4">
                    <p className="font-mono text-[9px] tracking-[0.12em] text-ink-muted">FOCUS / VISIBLE</p>
                    <button className="mt-5 rounded-medium border border-focus bg-surface px-3 py-2 text-xs outline-2 outline-offset-2 outline-selection ring-2 ring-focus/20 focus-visible:outline-focus" type="button">Focused control</button>
                    <p className="mt-4 text-xs text-ink-muted">Focus treatment</p>
                  </article>
                  <article className="min-h-36 rounded-medium border border-line bg-surface p-4">
                    <p className="font-mono text-[9px] tracking-[0.12em] text-ink-muted">DISABLED</p>
                    <button className="mt-5 cursor-not-allowed rounded-medium border border-line bg-surface-raised px-3 py-2 text-xs text-ink-disabled" disabled type="button">Unavailable</button>
                    <p className="mt-4 text-xs text-ink-muted">Disabled state</p>
                  </article>
                </div>
                {showFocus && (
                  <p className="mt-4 rounded-medium border border-focus bg-selection px-4 py-3 text-xs text-ink">
                    Focus preview is active. The actual focus indicator remains visible independently of colour.
                  </p>
                )}
              </section>
            )}

            {panel === "Motion" && (
              <section className="py-8">
                <div className="mb-6 flex items-end justify-between gap-4">
                  <div>
                    <p className="mb-2 font-mono text-[9px] tracking-[0.15em] text-ink-muted">03 / MOTION LANGUAGE</p>
                    <h2 className="text-xl font-semibold tracking-[-0.035em]">Motion with a purpose</h2>
                  </div>
                  <span className="font-mono text-[9px] tracking-[0.12em] text-ink-muted">REDUCED MOTION READY</span>
                </div>
                <div className="grid gap-3 sm:grid-cols-2">
                  {motionRows.map((item) => (
                    <article className="min-h-36 rounded-medium border border-line bg-surface p-4" key={item.label}>
                      <p className="font-mono text-[9px] tracking-[0.12em] text-ink-muted">{item.label.toUpperCase()}</p>
                      <div className="mt-5 flex h-9 items-center rounded-full bg-surface-raised px-2">
                        <span className={`size-6 rounded-full bg-ink ${item.animation} motion-reduce:animate-none`} />
                      </div>
                      <p className="mt-4 text-xs tabular-nums text-ink-muted">{item.duration} ms</p>
                    </article>
                  ))}
                </div>
                <div className="mt-5 flex items-center justify-between gap-4 rounded-medium border border-line bg-surface p-4">
                  <p className="text-xs leading-relaxed text-ink-muted">Motion is interrupted when the keyboard session changes. It never delays text entry.</p>
                  <Toggle checked={reducedMotion} onChange={setReducedMotion}>Reduce motion</Toggle>
                </div>
              </section>
            )}

            {panel === "Tokens" && (
              <section className="py-8">
                <div className="mb-6 flex items-end justify-between gap-4">
                  <div>
                    <p className="mb-2 font-mono text-[9px] tracking-[0.15em] text-ink-muted">04 / FOUNDATIONS</p>
                    <h2 className="text-xl font-semibold tracking-[-0.035em]">Semantic colour tokens</h2>
                  </div>
                  <span className="font-mono text-[9px] tracking-[0.12em] text-ink-muted">SOURCE: DESIGN/TOKENS</span>
                </div>
                <div className="grid gap-2 sm:grid-cols-2 xl:grid-cols-3">
                  {tokenGroups.map(([name, value]) => (
                    <article className="flex items-center gap-3 rounded-medium border border-line bg-surface p-3" key={name}>
                      <span aria-hidden="true" className={`size-9 shrink-0 rounded-small border border-black/10 ${colors[name] ?? "bg-surface-raised"}`} />
                      <div className="min-w-0">
                        <p className="truncate text-xs font-medium">{name}</p>
                        <p className="mt-1 font-mono text-[10px] text-ink-muted">{value}</p>
                      </div>
                    </article>
                  ))}
                </div>
              </section>
            )}
          </div>

          <footer className="mt-6 flex flex-wrap justify-between gap-3 border-t border-line pt-4 font-mono text-[8px] tracking-[0.12em] text-ink-muted">
            <span>KEELTYPE / DESIGN ENGINEERING</span>
            <span>PREVIEW DATA ONLY · NO NETWORK CALLS</span>
          </footer>
        </section>
      </div>
    </main>
  );
}
