# SampleVideo

安卓应用，简易本地视频，获取所有文件权限即可扫描使用

首次安装首次播放需等待 30s 多 才能正常运行。

## 下载安装



## 功能特性

- **基本功能**: 视频播放与搜索、列表、队列、详情、扫描文件、定时器、黑白主题

- **本地缓存**: 使用 Room 数据库记忆扫描位置

## 运行截图

| 首页 | 列表页                                                                           | 播放页                                                                          |
| --- |-------------------------------------------------------------------------------|------------------------------------------------------------------------------|
| <img src="screenshots/Screenshot_20261130_222502.png" width="300" alt="主页"> | <img src="screenshots/Screenshot_20261130_222539.png" width="300" alt="列表页"> | <img src="screenshots/Screenshot_20261130_222628.png" width="300" alt="播放页"> |

## 架构

```mermaid
graph TB
        A0[scan local storage] --> A
        A[video database] --> B[repository]
        B --> C[Player 单例] 
        B --> C1[playlist]
        C --> D[ui]
        C1 --> D
        D --> F[datastore]
        F --> D
```

## 技术栈

以 kotlin 为开发语言，compose 为界面的基础，使用 material3 compose 作主题。利用 libvlc-android 作为播放器内核实现几乎视频全格式播放

this project uses libvlc-android licensed under the LGPLv2.1 or later.

## 经历

全部由 **发布 - 订阅** 模式来处理响应。使用kotlin flow 和 object 单例来处理，compose只负责ui展示，去除viewmodel。还是以单向数据流的形式作为开发模式。

问题：目前最大的bug是：首次安装首次播放需要等待 **30s 多**，后续基本上秒播放。不知道是 libvlc 的问题还是 设计播放顺序出问题？？

暂时解决方案：在首次安装首次播放，扫描的时间，加上强制等待加载30s ，不用在播放页等待30s ，从而提升用户体验。
## 开源协议

```text
Copyright [2026] [pointchange]

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License
You may obtain a copy of the License at

http://www.apache.org/licenses/LICENSE-2.0
```
