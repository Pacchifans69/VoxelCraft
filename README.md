Voxel

![alt text](https://img.shields.io/badge/Language-Java_17+-orange?style=flat-square&logo=java)


![alt text](https://img.shields.io/badge/Renderer-Software_Only-blue?style=flat-square)


![alt text](https://img.shields.io/badge/Build-Gradle-green?style=flat-square)


![alt text](https://img.shields.io/badge/License-MIT-lightgrey?style=flat-square)

VoxelCraft is a **3D voxel sandbox game engine that is completely independent of external graphics libraries (such as OpenGL, LWJGL, or DirectX). It relies entirely on its own implementation.

The entire rendering pipeline, math libraries, physics collision detection, and world generation algorithms are implemented from scratch using **Pure Java. This project explores the fundamental principles of computer graphics, demonstrating how to construct an interactive 3D world solely through CPU algorithms without any GPU hardware acceleration.

🚧 : This project is an educational graphics experiment using CPU software rendering, focused on learning rather than achieving commercial-grade performance.

<p align="center">
<img src="path/to/your/screenshot.png" alt="VoxelCraft Demo" width="600"/>
</p>

✨ Core Features
1. Custom Graphics Engine

Zero Dependencies: Rejecting black-box APIs, manually implementing the transformation from 3D coordinates to the 2D screen.

Mathematical Libraries: Hand-coded ‘Vector3’, ‘Vector3f’, ‘Matrix4f’ to implement coordinate transformations and perspective projection matrix operations.

Rendering Pipeline:

Implemented rasterization algorithms.

Z-Buffer (depth buffer) for pixel occlusion handling

Back-Face Culling for rendering optimization

2. Voxel World

Chunk System: Manages the world using a 16x16x16 chunk data structure.

Greedy Mesh Construction: Intelligently removes hidden internal surfaces, significantly reducing polygon count.

Procedural Generation: Integrates Perlin Noise to generate undulating natural hills.

3. Lighting and Visuals

Half-Lambert Shading: Resolves “dead black” backlit surfaces, providing soft shadow details.

Natural Color Palette: Dynamic shading based on block type and orientation (e.g., grass block tops are green, sides are brown).

High-Precision Ray Detection: Uses DDA algorithm for accurate block selection box rendering.

4. Interaction and Physics

FPS Camera: Euler angle (Pitch/Yaw) view control with gimbal lock protection.

Physics Collision: AABB bounding box collision detection supporting wall sliding (simplified Separating Axis Theorem).

Block Operations:

Left Click: Destroy block.

Right-click: Place block (with distance and collision checks).

🎮 Controls
Key/Action    Function
W, A, S, D    Move forward/backward, left/right
Space    Fly upward/jump
Shift    Fly downward
Mouse movement    Rotate view
Left mouse button    Destroy block
Right mouse button    Place block
ESC    Unlock mouse / Exit controls
🛠️ Installation & Execution
Environment Requirements

JDK 17 or higher

Gradle (recommended to use project's included gradlew)

Steps

Clone the repository

code
Bash
download
content_copy
expand_less
git clone https://github.com/YourUsername/VoxelCraft.git
cd VoxelCraft

Build and Run (Linux/macOS)

code
Bash
download
content_copy
expand_less
./gradlew run

Build and Run (Windows)

code
Cmd
download
content_copy
expand_less
gradlew.run
🧠 Technical Details Architecture

The engine adopts a classic loop architecture: Update-Render

📁 Project Structure

src/main/java/engine/core: Game loop, window management (). GameEngine

src/main/java/engine/render: Soft renderer (), camera (RendererCamera).

src/main/java/engine/math: Linear algebra library (, Matrix4fVector3f).

src/main/java/engine/world: Voxel data management (World, ChunkBlock).

src/main/java/engine/input: Input processing and ray casting (InputHandler).

📐 Core Algorithm Highlights

Ray Casting: Upgraded from Stepping to DDA (Digital Differential Analyzer) algorithm, resolving precision issues in airborne block placement and center offset.

Rendering Optimization: Performs neighbor checks during Chunk mesh generation, rendering only air-exposed faces to reduce vertex count by an order of magnitude.

Single Source of Truth: Ray vectors computed via inverse view matrix transformation ensures absolute pixel-level alignment between physics logic and rendered visuals.

🔮 Roadmap

Implement multithreaded rasterization to boost FPS.

Add frustum culling.

Support basic texture mapping.

Implement simple fluids (water/magma).

📄 License

This project is open-source under the MIT License.

🙌 Acknowledgments

Thanks to Ken Perlin for inventing the noise algorithm.

Inspiration from Minecraft.

Made with ❤️ and pure Math.

Translated with DeepL.com (free version)
