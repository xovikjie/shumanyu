# 二进制文件说明

图标、图片和 `gradle-wrapper.jar` 以 `.b64` 文本形式存放在仓库里，GitHub Actions 构建时会先把它们还原成原文件再打包。源码内容与 v4 包一致，没有 signing/ 和任何密钥文件。
