import { useEffect, useRef, useState } from "react";
import * as THREE from "three";
import { RoundedBoxGeometry } from "three/addons/geometries/RoundedBoxGeometry.js";

type Props = {
  reducedMotion: boolean;
};

export default function ThreeKeyScene({ reducedMotion }: Props) {
  const canvasRef = useRef<HTMLCanvasElement>(null);
  const [unavailable, setUnavailable] = useState(false);

  useEffect(() => {
    const canvas = canvasRef.current;
    const container = canvas?.parentElement;
    if (!canvas || !container) return;

    let renderer: THREE.WebGLRenderer;
    try {
      renderer = new THREE.WebGLRenderer({
        canvas,
        alpha: true,
        antialias: true,
        powerPreference: "low-power",
      });
    } catch {
      setUnavailable(true);
      return;
    }

    setUnavailable(false);
    renderer.outputColorSpace = THREE.SRGBColorSpace;
    renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.5));
    renderer.setClearColor(0x000000, 0);

    const scene = new THREE.Scene();
    const camera = new THREE.PerspectiveCamera(36, 1, 0.1, 100);
    camera.position.set(0, 5.4, 10.5);
    camera.lookAt(0, 0, 0);

    scene.add(new THREE.HemisphereLight(0xffffff, 0x777d76, 2.2));

    const keyLight = new THREE.DirectionalLight(0xffffff, 3.2);
    keyLight.position.set(-4, 8, 6);
    scene.add(keyLight);

    const fillLight = new THREE.DirectionalLight(0xbfc6bf, 1.1);
    fillLight.position.set(5, 3, -5);
    scene.add(fillLight);

    const keyboard = new THREE.Group();
    keyboard.rotation.x = -0.34;
    keyboard.rotation.y = -0.13;
    scene.add(keyboard);

    const geometry = new RoundedBoxGeometry(0.82, 0.13, 0.66, 4, 0.07);
    const keyMaterials = [
      new THREE.MeshStandardMaterial({ color: 0xfafbf9, roughness: 0.48, metalness: 0.02 }),
      new THREE.MeshStandardMaterial({ color: 0xd5d9d4, roughness: 0.62, metalness: 0.01 }),
    ];

    const rowLengths = [9, 8, 7];
    rowLengths.forEach((length, row) => {
      for (let column = 0; column < length; column += 1) {
        const key = new THREE.Mesh(geometry, keyMaterials[(row + column) % keyMaterials.length]);
        const offset = (length - 1) / 2;
        key.position.set((column - offset) * 0.96 + row * 0.12, 0, (row - 1) * 0.82);
        key.rotation.z = row === 2 ? 0.035 : 0;
        keyboard.add(key);
      }
    });

    let isVisible = true;
    const resize = () => {
      const { width, height } = container.getBoundingClientRect();
      if (width <= 0 || height <= 0) return;
      renderer.setSize(width, height, false);
      camera.aspect = width / height;
      camera.updateProjectionMatrix();
      renderer.render(scene, camera);
    };

    const draw = () => {
      if (!reducedMotion) {
        keyboard.rotation.y += 0.0009;
        keyboard.rotation.x = -0.34 + Math.sin(performance.now() * 0.00025) * 0.012;
      }
      renderer.render(scene, camera);
    };

    const syncAnimation = () => {
      if (reducedMotion || document.hidden || !isVisible) {
        renderer.setAnimationLoop(null);
        renderer.render(scene, camera);
      } else {
        renderer.setAnimationLoop(draw);
      }
    };

    const resizeObserver = new ResizeObserver(resize);
    resizeObserver.observe(container);

    const intersectionObserver = typeof IntersectionObserver === "undefined"
      ? null
      : new IntersectionObserver(([entry]) => {
          isVisible = entry.isIntersecting;
          syncAnimation();
        }, { threshold: 0.05 });

    intersectionObserver?.observe(container);
    document.addEventListener("visibilitychange", syncAnimation);
    resize();
    syncAnimation();

    return () => {
      renderer.setAnimationLoop(null);
      resizeObserver.disconnect();
      intersectionObserver?.disconnect();
      document.removeEventListener("visibilitychange", syncAnimation);
      geometry.dispose();
      keyMaterials.forEach((material) => material.dispose());
      renderer.dispose();
    };
  }, [reducedMotion]);

  if (unavailable) {
    return (
      <div
        aria-label="Three-dimensional keyboard preview is unavailable in this browser"
        className="grid h-full w-full place-items-center bg-surface-raised"
        role="img"
      >
        <span className="rounded-medium border border-line bg-surface px-4 py-2 font-mono text-[9px] tracking-[0.12em] text-ink-muted">
          3D PREVIEW UNAVAILABLE
        </span>
      </div>
    );
  }

  return (
    <div aria-label="Three-dimensional monochrome keyboard keycap preview" className="h-full w-full" role="img">
      <canvas aria-hidden="true" className="h-full w-full" ref={canvasRef} />
    </div>
  );
}
