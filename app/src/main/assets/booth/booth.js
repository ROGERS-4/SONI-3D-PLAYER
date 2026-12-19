// SONI DJ 3D — Phase 1 Booth Preview
// Renders a lightweight WebGL scene of two turntables + mixer using raw WebGL
// (no external three.js dependency at this phase to keep APK small and offline).
// Phase 2 will replace this with a full three.js scene.

(function () {
    const canvas = document.getElementById("booth");
    const gl = canvas.getContext("webgl");
    if (!gl) {
        document.getElementById("label").textContent = "WebGL not supported on this device";
        return;
    }

    function resize() {
        const dpr = Math.min(window.devicePixelRatio || 1, 2);
        canvas.width = canvas.clientWidth * dpr;
        canvas.height = canvas.clientHeight * dpr;
        gl.viewport(0, 0, canvas.width, canvas.height);
    }
    window.addEventListener("resize", resize);
    resize();

    // Minimal shader: solid color with slight vertical gradient
    const vs = `
        attribute vec2 p;
        varying vec2 vUv;
        void main() {
            vUv = (p + 1.0) * 0.5;
            gl_Position = vec4(p, 0.0, 1.0);
        }
    `;
    const fs = `
        precision mediump float;
        varying vec2 vUv;
        uniform float uTime;
        void main() {
            vec2 uv = vUv;
            // Left deck glow (blue)
            float left = smoothstep(0.35, 0.0, uv.x);
            // Right deck glow (red)
            float right = smoothstep(0.65, 1.0, uv.x);
            // Center mixer
            float center = 1.0 - abs(uv.x - 0.5) * 4.0;
            center = clamp(center, 0.0, 1.0);

            vec3 bg = vec3(0.03, 0.035, 0.05);
            vec3 blue = vec3(0.14, 0.55, 1.0);
            vec3 red  = vec3(1.0, 0.19, 0.31);
            vec3 purp = vec3(0.71, 0.30, 1.0);

            // Rotating vinyl circles
            vec2 cA = vec2(0.22, 0.5);
            vec2 cB = vec2(0.78, 0.5);
            float dA = length((uv - cA) * vec2(1.6, 1.0));
            float dB = length((uv - cB) * vec2(1.6, 1.0));
            float ringA = smoothstep(0.18, 0.17, dA) * smoothstep(0.13, 0.14, dA);
            float ringB = smoothstep(0.18, 0.17, dB) * smoothstep(0.13, 0.14, dB);
            float innerA = smoothstep(0.09, 0.08, dA);
            float innerB = smoothstep(0.09, 0.08, dB);
            float spin = sin(atan((uv.y - 0.5) * 2.0, uv.x - 0.22) * 8.0 - uTime * 4.0) * 0.5 + 0.5;
            float spinB = sin(atan((uv.y - 0.5) * 2.0, uv.x - 0.78) * 8.0 - uTime * 4.0) * 0.5 + 0.5;

            vec3 col = bg;
            col += blue * (ringA * 0.6 + innerA * 0.3);
            col += red  * (ringB * 0.6 + innerB * 0.3);
            col += purp * center * 0.15;
            col += blue * ringA * spin * 0.15;
            col += red  * ringB * spinB * 0.15;
            col += vec3(1.0) * smoothstep(0.012, 0.0, dA) * 0.7;
            col += vec3(1.0) * smoothstep(0.012, 0.0, dB) * 0.7;

            // Center mixer knobs
            vec2 mk = vec2(0.5, 0.45);
            float dM = length((uv - mk) * vec2(2.0, 1.0));
            col += purp * smoothstep(0.06, 0.05, dM) * 0.4;

            gl_FragColor = vec4(col, 1.0);
        }
    `;

    function compile(type, src) {
        const s = gl.createShader(type);
        gl.shaderSource(s, src);
        gl.compileShader(s);
        if (!gl.getShaderParameter(s, gl.COMPILE_STATUS)) {
            console.error(gl.getShaderInfoLog(s));
        }
        return s;
    }

    const prog = gl.createProgram();
    gl.attachShader(prog, compile(gl.VERTEX_SHADER, vs));
    gl.attachShader(prog, compile(gl.FRAGMENT_SHADER, fs));
    gl.linkProgram(prog);
    gl.useProgram(prog);

    const buf = gl.createBuffer();
    gl.bindBuffer(gl.ARRAY_BUFFER, buf);
    gl.bufferData(
        gl.ARRAY_BUFFER,
        new Float32Array([-1, -1, 1, -1, -1, 1, -1, 1, 1, -1, 1, 1]),
        gl.STATIC_DRAW
    );
    const pLoc = gl.getAttribLocation(prog, "p");
    gl.enableVertexAttribArray(pLoc);
    gl.vertexAttribPointer(pLoc, 2, gl.FLOAT, false, 0, 0);

    const tLoc = gl.getUniformLocation(prog, "uTime");
    let start = performance.now();

    function render() {
        gl.uniform1f(tLoc, (performance.now() - start) / 1000.0);
        gl.drawArrays(gl.TRIANGLES, 0, 6);
        requestAnimationFrame(render);
    }
    render();
})();