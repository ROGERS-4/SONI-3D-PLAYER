// SONI DJ 3D — Phase 2 Realistic 3D Booth (Three.js)
// Requires three.min.js at assets/booth/three.min.js

(function () {
    if (typeof THREE === "undefined") {
        document.body.innerHTML =
            "<div style='color:#FF304F;padding:14px;font-size:13px'>three.min.js missing</div>";
        return;
    }

    const canvas = document.getElementById("booth");
    const hudA = document.getElementById("deckA");
    const hudB = document.getElementById("deckB");
    const hudFps = document.getElementById("fps");

    const renderer = new THREE.WebGLRenderer({
        canvas: canvas,
        antialias: window.devicePixelRatio < 2.5,
        powerPreference: "high-performance",
        alpha: false
    });
    let quality = "medium";
    renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
    renderer.setSize(canvas.clientWidth, canvas.clientHeight, false);
    renderer.shadowMap.enabled = (quality !== "low");
    renderer.shadowMap.type = THREE.PCFSoftShadowMap;
    renderer.toneMapping = THREE.ACESFilmicToneMapping;
    renderer.toneMappingExposure = 1.1;

    const scene = new THREE.Scene();
    scene.background = new THREE.Color(0x08090d);
    scene.fog = new THREE.Fog(0x08090d, 16, 30);

    const camera = new THREE.PerspectiveCamera(
        44, canvas.clientWidth / canvas.clientHeight, 0.1, 100
    );
    camera.position.set(0, 5.6, 9.2);
    camera.lookAt(0, 1.0, 0);

    // Lights
    scene.add(new THREE.AmbientLight(0x30323f, 0.9));

    const key = new THREE.DirectionalLight(0xffffff, 1.2);
    key.position.set(6, 12, 8);
    key.castShadow = true;
    key.shadow.mapSize.width = 512;
    key.shadow.mapSize.height = 512;
    key.shadow.camera.left = -14;
    key.shadow.camera.right = 14;
    key.shadow.camera.top = 10;
    key.shadow.camera.bottom = -10;
    scene.add(key);

    const blueLight = new THREE.PointLight(0x258bff, 6, 14, 2);
    blueLight.position.set(-6, 2.4, 2.5);
    scene.add(blueLight);

    const redLight = new THREE.PointLight(0xff304f, 6, 14, 2);
    redLight.position.set(6, 2.4, 2.5);
    scene.add(redLight);

    const purpleLight = new THREE.PointLight(0xb64cff, 4, 12, 2);
    purpleLight.position.set(0, 2.6, 3.2);
    scene.add(purpleLight);

    // Materials
    const metalDark = new THREE.MeshStandardMaterial({ color: 0x1a1d26, roughness: 0.55, metalness: 0.85 });
    const metalMid = new THREE.MeshStandardMaterial({ color: 0x2a2e3a, roughness: 0.42, metalness: 0.9 });
    const metalLight = new THREE.MeshStandardMaterial({ color: 0x3c4150, roughness: 0.35, metalness: 0.95 });
    const blackVinyl = new THREE.MeshStandardMaterial({ color: 0x0a0a0c, roughness: 0.3, metalness: 0.35 });
    const labelA = new THREE.MeshStandardMaterial({ color: 0x258bff, roughness: 0.6, metalness: 0.2, emissive: 0x0a2a55 });
    const labelB = new THREE.MeshStandardMaterial({ color: 0xff304f, roughness: 0.6, metalness: 0.2, emissive: 0x5a0a18 });
    const chrome = new THREE.MeshStandardMaterial({ color: 0xc9d0dc, roughness: 0.18, metalness: 1.0 });

    // Floor
    const floor = new THREE.Mesh(
        new THREE.PlaneGeometry(40, 40),
        new THREE.MeshStandardMaterial({ color: 0x0a0b10, roughness: 0.9, metalness: 0.1 })
    );
    floor.rotation.x = -Math.PI / 2;
    floor.position.y = -0.02;
    floor.receiveShadow = true;
    scene.add(floor);

    function buildTurntable(labelColor, x) {
        const g = new THREE.Group();
        g.position.set(x, 0, 0);

        const housing = new THREE.Mesh(new THREE.BoxGeometry(5.6, 0.55, 4.4), metalDark);
        housing.position.y = 0.28;
        housing.castShadow = true;
        housing.receiveShadow = true;
        g.add(housing);

        const plate = new THREE.Mesh(new THREE.BoxGeometry(5.4, 0.05, 4.2), metalMid);
        plate.position.y = 0.58;
        g.add(plate);

        const platter = new THREE.Mesh(new THREE.CylinderGeometry(1.85, 1.85, 0.14, 64), metalLight);
        platter.position.set(-0.6, 0.68, 0.15);
        platter.castShadow = true;
        g.add(platter);

        const vinylPivot = new THREE.Group();
        vinylPivot.position.set(-0.6, 0.79, 0.15);

        const vinyl = new THREE.Mesh(new THREE.CylinderGeometry(1.78, 1.78, 0.05, 64), blackVinyl);
        vinyl.castShadow = true;
        vinylPivot.add(vinyl);

        for (let r = 1.72; r > 0.66; r -= 0.14) {
            const groove = new THREE.Mesh(
                new THREE.TorusGeometry(r, 0.006, 6, 64),
                new THREE.MeshStandardMaterial({ color: 0x1c1c22, roughness: 0.4, metalness: 0.8 })
            );
            groove.rotation.x = Math.PI / 2;
            groove.position.y = 0.031;
            vinylPivot.add(groove);
        }

        const label = new THREE.Mesh(
            new THREE.CylinderGeometry(0.62, 0.62, 0.055, 48),
            labelColor === "A" ? labelA : labelB
        );
        label.position.y = 0.031;
        vinylPivot.add(label);

        const marker = new THREE.Mesh(
            new THREE.BoxGeometry(0.05, 0.01, 0.55),
            new THREE.MeshStandardMaterial({ color: 0xffffff, emissive: 0xffffff, emissiveIntensity: 0.35 })
        );
        marker.position.set(0, 0.06, -0.3);
        vinylPivot.add(marker);

        const spindle = new THREE.Mesh(new THREE.CylinderGeometry(0.07, 0.07, 0.18, 16), chrome);
        spindle.position.y = 0.09;
        vinylPivot.add(spindle);

        g.add(vinylPivot);

        // Tonearm
        const armBase = new THREE.Mesh(new THREE.CylinderGeometry(0.28, 0.28, 0.16, 24), metalLight);
        armBase.position.set(2.05, 0.68, -1.3);
        g.add(armBase);

        const cw = new THREE.Mesh(new THREE.CylinderGeometry(0.16, 0.16, 0.35, 16), metalMid);
        cw.rotation.z = Math.PI / 2;
        cw.position.set(2.35, 0.82, -1.3);
        g.add(cw);

        const arm = new THREE.Mesh(new THREE.CylinderGeometry(0.045, 0.045, 2.9, 12), chrome);
        arm.position.set(1.1, 0.86, -0.2);
        arm.rotation.z = Math.PI / 2.6;
        arm.rotation.y = 0.35;
        g.add(arm);

        const headShell = new THREE.Mesh(new THREE.BoxGeometry(0.32, 0.1, 0.18), metalMid);
        headShell.position.set(-0.35, 0.72, 0.65);
        headShell.rotation.y = 0.35;
        g.add(headShell);

        const stylus = new THREE.Mesh(new THREE.ConeGeometry(0.05, 0.14, 8), chrome);
        stylus.position.set(-0.35, 0.63, 0.65);
        stylus.rotation.x = Math.PI;
        g.add(stylus);

        const led = new THREE.Mesh(
            new THREE.SphereGeometry(0.08, 12, 12),
            new THREE.MeshStandardMaterial({
                color: labelColor === "A" ? 0x258bff : 0xff304f,
                emissive: labelColor === "A" ? 0x258bff : 0xff304f,
                emissiveIntensity: 1.2
            })
        );
        led.position.set(-2.4, 0.68, -1.75);
        g.add(led);

        scene.add(g);
        return { group: g, vinylPivot: vinylPivot };
    }

    const deckA = buildTurntable("A", -4.6);
    const deckB = buildTurntable("B", 4.6);

    // Central mixer
    const mixer = new THREE.Group();
    const mixerBody = new THREE.Mesh(new THREE.BoxGeometry(3.4, 0.7, 4.2), metalDark);
    mixerBody.position.y = 0.35;
    mixerBody.castShadow = true;
    mixer.add(mixerBody);
    const mixerPlate = new THREE.Mesh(new THREE.BoxGeometry(3.25, 0.05, 4.05), metalMid);
    mixerPlate.position.y = 0.72;
    mixer.add(mixerPlate);

    function buildKnob(x, z, color) {
        const g = new THREE.Group();
        const base = new THREE.Mesh(new THREE.CylinderGeometry(0.24, 0.26, 0.14, 24), metalDark);
        base.position.y = 0.08;
        g.add(base);
        const cap = new THREE.Mesh(new THREE.CylinderGeometry(0.2, 0.22, 0.18, 24), metalLight);
        cap.position.y = 0.2;
        g.add(cap);
        const indicator = new THREE.Mesh(
            new THREE.BoxGeometry(0.045, 0.02, 0.2),
            new THREE.MeshStandardMaterial({ color: color, emissive: color, emissiveIntensity: 0.6 })
        );
        indicator.position.set(0, 0.3, -0.12);
        g.add(indicator);
        g.position.set(x, 0.75, z);
        mixer.add(g);
        return g;
    }

    buildKnob(-1.05, -1.1, 0x258bff);
    buildKnob(-1.05, -0.35, 0x258bff);
    buildKnob(-1.05, 0.4, 0x258bff);
    buildKnob(1.05, -1.1, 0xff304f);
    buildKnob(1.05, -0.35, 0xff304f);
    buildKnob(1.05, 0.4, 0xff304f);
    buildKnob(0, -1.1, 0xb64cff);
    buildKnob(0, -0.35, 0xb64cff);

    const xfSlider = new THREE.Mesh(new THREE.BoxGeometry(2.6, 0.05, 0.12), metalDark);
    xfSlider.position.set(0, 0.78, 1.35);
    mixer.add(xfSlider);

    const xfCap = new THREE.Mesh(new THREE.BoxGeometry(0.36, 0.18, 0.34), metalLight);
    xfCap.position.set(0, 0.88, 1.35);
    mixer.add(xfCap);

    scene.add(mixer);

    // State
    let angleA = 0, angleB = 0;
    let playingA = false, playingB = false;
    let scratchA = 0, scratchB = 0;
    let dragA = false, dragB = false;

    const raycaster = new THREE.Raycaster();
    const pointer = new THREE.Vector2();

    function updatePointer(evt) {
        const rect = canvas.getBoundingClientRect();
        const x = (evt.touches ? evt.touches[0].clientX : evt.clientX);
        const y = (evt.touches ? evt.touches[0].clientY : evt.clientY);
        pointer.x = ((x - rect.left) / rect.width) * 2 - 1;
        pointer.y = -((y - rect.top) / rect.height) * 2 + 1;
    }

    function pickDeck() {
        raycaster.setFromCamera(pointer, camera);
        const hitA = raycaster.intersectObject(deckA.vinylPivot, true);
        const hitB = raycaster.intersectObject(deckB.vinylPivot, true);
        if (hitA.length > 0 && (hitB.length === 0 || hitA[0].distance < hitB[0].distance)) return "A";
        if (hitB.length > 0) return "B";
        return null;
    }

    let lastX = 0;

    function onDown(evt) {
        updatePointer(evt);
        const d = pickDeck();
        const cx = evt.touches ? evt.touches[0].clientX : evt.clientX;
        if (d === "A") { dragA = true; lastX = cx; }
        if (d === "B") { dragB = true; lastX = cx; }
    }
    function onMove(evt) {
        if (!dragA && !dragB) return;
        updatePointer(evt);
        const cx = evt.touches ? evt.touches[0].clientX : evt.clientX;
        const dx = cx - lastX;
        lastX = cx;
        if (dragA) scratchA = dx * 0.03;
        if (dragB) scratchB = dx * 0.03;
    }
    function onUp() {
        dragA = false; dragB = false;
        scratchA = 0; scratchB = 0;
    }

    canvas.addEventListener("touchstart", onDown, { passive: true });
    canvas.addEventListener("touchmove", onMove, { passive: true });
    canvas.addEventListener("touchend", onUp, { passive: true });
    canvas.addEventListener("mousedown", onDown);
    canvas.addEventListener("mousemove", onMove);
    canvas.addEventListener("mouseup", onUp);

    function resize() {
        const w = canvas.clientWidth;
        const h = canvas.clientHeight;
        renderer.setSize(w, h, false);
        camera.aspect = w / h;
        camera.updateProjectionMatrix();
    }
    window.addEventListener("resize", resize);
    resize();

    // Public API (called from Kotlin via evaluateJavascript)
    window.SoniBooth = {
        setPlay: function (deck, playing) {
            if (deck === "A") playingA = playing;
            if (deck === "B") playingB = playing;
        },
        setQuality: function (q) {
            quality = q;
            renderer.shadowMap.enabled = (q !== "low");
        },
        getAngles: function () {
            return { a: angleA, b: angleB };
        }
    };

    // Notify native side that we're ready
    if (window.SoniNative && typeof window.SoniNative.onBoothReady === "function") {
        window.SoniNative.onBoothReady();
    }

    // Animation loop
    let prevT = performance.now();
    let frames = 0, fpsT = 0;

    function loop() {
        const now = performance.now();
        const dt = Math.min((now - prevT) / 1000, 0.05);
        prevT = now;

        const speed = 2.4;
        if (dragA) {
            angleA += scratchA;
        } else if (playingA) {
            angleA += speed * dt;
        }
        if (dragB) {
            angleB += scratchB;
        } else if (playingB) {
            angleB += speed * dt;
        }

        deckA.vinylPivot.rotation.y = angleA;
        deckB.vinylPivot.rotation.y = angleB;

        // HUD
        hudA.textContent = "A: " + ((angleA * 57.2958) % 360).toFixed(1) + "°";
        hudB.textContent = "B: " + ((angleB * 57.2958) % 360).toFixed(1) + "°";

        frames++;
        fpsT += dt;
        if (fpsT >= 1) {
            hudFps.textContent = "FPS: " + Math.round(frames / fpsT);
            frames = 0;
            fpsT = 0;
        }

        renderer.render(scene, camera);
        requestAnimationFrame(loop);
    }
    loop();
})();