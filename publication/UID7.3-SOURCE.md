# HMA-OSS-UID 7.3 源码说明

本源码以 HMA-OSS master 179 的本地 UID 7.0 工程和 7.1～7.3 的制作记录为基础整理。原 7.3 刷入包是在既有编译产物上修改并重新打包的；此源码为之后补齐的对应工程。

- 管理器和模块版本为 `HMA-OSS-master-179-UID-7.3`，版本码为 `7304679`。
- 使用 `build_uid_native.py` 构建 ARM64 后端，并构建 `:zygote:assembleRelease`；随后运行 `package_uid_payload.py`，将匹配的后端写入管理器资源，再构建 `:app:assembleRelease`。
- 原 7.3 管理器未包含旧的 dex 优化配置。可使用 `publication/strip_manager_profiles.py <输入 APK> <输出 APK>` 生成去除这些文件的未签名 APK，再使用自己的签名配置对齐并签名。
- 运行 `publication/manager-migration/build_helper.py` 构建迁移辅助程序，使用 `publication/package_module.py` 将管理器、后端、原生库、辅助程序与证书打包为模块。签名证书和生成后端中的证书必须匹配；不要提交密钥文件或密码。
- `external/AndroidVMTools` 对应提交 `3699476ebb65b0c7473fd3b8973ebb8242ed4e81`。源码压缩包包含该依赖的源码；Git 仓库使用子模块。

本地验证中，重建的后端 DEX、ARM64 库及迁移辅助程序与原 7.3 刷入包逐字节一致；重建的刷入包与原包具有相同文件清单，重新编译的管理器 APK 和对应资源校验文件不同。管理器版本、内嵌后端和三种语言的捐赠提示文字已对照原包。按照维护者的要求，公开源码中的收款码图片已替换为占位图；原始刷入包中的图片保持不变。重新编译的 APK 不声称与原 APK 逐字节相同。
