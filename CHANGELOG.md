## 1.4.23
- Synced upstream Polyfrost/Polydium through 1.4.23 (112 commits since 1.4.5)
- Vulkan: device-loss recovery, swapchain acquire fixes, Vulkan 1.0 fallback, command-buffer shutdown and indirect terrain draws on OpenGL
- Performance: entity culling prefetch, particle collision scan, debug line and allocation hot-spot fixes
- Compatibility: Iris, Sodium, Xaero's, Distant Horizons, Bobby, ScalableLux, Particle Core, Mount Opacity and RFU fixes
- Added a GPU profiler command (`-Dpolydium.gpuProfiler=true`, `/polydium gpuprofile`) and an Experimental Borderless toggle
- Enforced minimum Sodium versions per Minecraft version
- This fork keeps Cloth Config + ModMenu for its settings screen instead of upstream's OneConfig

## 1.4.5
- Optimize allocations in Sodium code
- Fix horrible chunk graphical corruption on Intel Arc GPUs
- Fix compat with Iris on 26.2+
- Fix parallel block state cache initialization
