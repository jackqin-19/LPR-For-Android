# 车牌识别应用 (License Plate Recognition)

这是一款基于Android平台的车牌识别应用，利用百度AI开放平台的OCR服务实现车牌信息的快速识别和提取。

## 功能特点

- **多来源识别**：支持通过相机拍照或从相册选择图片进行车牌识别
- **多模式识别**：可切换单车牌识别和多车牌识别模式
- **详细识别信息**：识别结果包含车牌号码、颜色、类型和可信度等信息
- **历史记录管理**：自动保存所有识别结果，支持历史记录查看
- **便捷操作**：支持一键复制识别结果、长按保存图片到图库
- **友好界面**：简洁直观的用户界面，操作流程清晰

## 技术栈

- **开发语言**：Java
- **开发框架**：Android SDK (API 21+)
- **网络请求**：Retrofit2 + OkHttp3
- **JSON解析**：Gson
- **图片处理**：Glide
- **本地数据存储**：Room Database
- **API服务**：百度AI开放平台 - 车牌识别服务
- **UI组件**：AndroidX, RecyclerView, CardView
- **生命周期管理**：ViewModel, LiveData

## 项目结构

```
com.example.lpr/
├── MainActivity.java       # 应用主界面，处理拍照和相册选择
├── ResultActivity.java     # 结果展示界面，显示识别结果
├── HistoryActivity.java    # 历史记录界面
├── adapter/                # 适配器类
│   └── HistoryAdapter.java # 历史记录列表适配器
├── api/                    # API相关类
│   ├── ApiUtils.java       # API工具类
│   ├── BaiduApiService.java # 百度API服务接口
│   ├── LicensePlateResponse.java # 车牌识别响应模型
│   └── TokenResponse.java  # 访问令牌响应模型
├── database/               # 数据库相关
│   ├── LicensePlateDao.java # 数据访问对象
│   └── LicensePlateDatabase.java # 数据库类
├── model/                  # 数据模型
│   ├── HistoryRecord.java  # 历史记录模型
│   └── LicensePlateResult.java # 车牌识别结果模型
├── repository/             # 数据仓库
│   └── LicensePlateRepository.java # 数据仓库类
├── utils/                  # 工具类
│   ├── Constants.java      # 常量定义
│   └── PermissionUtils.java # 权限处理工具
└── viewmodel/              # 视图模型
    └── LicensePlateViewModel.java # 车牌识别视图模型
```

## 安装与配置

### 前置条件

- Android Studio 4.0 或更高版本
- Android SDK Platform 36 或更高版本
- Android设备或模拟器运行Android 5.0 (API 21) 或更高版本
- 百度AI开放平台账号，用于获取API Key和Secret Key

### 配置步骤

1. 克隆或下载项目代码
2. 使用Android Studio打开项目
3. 在 `com.example.lpr.utils.Constants.java` 文件中配置您的百度AI开放平台API Key和Secret Key：
   ```java
   public static final String API_KEY = "您的API Key";
   public static final String SECRET_KEY = "您的Secret Key";
   ```
4. 同步Gradle项目
5. 编译并运行应用

## 使用说明

### 基本操作

1. **启动应用**：打开应用后，系统会自动连接百度AI服务并获取访问令牌
2. **选择识别方式**：
   - 点击「相机」按钮拍摄车辆照片
   - 点击「相册」按钮选择已有的车辆照片
3. **设置识别模式**：勾选「多车牌识别」复选框可同时识别图片中的多个车牌
4. **查看结果**：识别完成后，系统会显示识别结果，包括：
   - 车牌号码
   - 车牌颜色（蓝色、黄色、黑色、白色、绿色等）
   - 车牌类型
   - 识别可信度
5. **复制结果**：点击「复制」按钮可将车牌号码复制到剪贴板
6. **保存图片**：长按识别图片可将图片保存到设备图库
7. **查看历史**：点击「历史」按钮可查看所有识别记录

### 权限说明

应用需要以下权限才能正常运行：

- **相机权限**：用于拍摄车辆照片
- **存储权限**：用于访问相册中的图片和保存识别结果

## 常见问题

1. **识别失败怎么办？**
   - 确保图片清晰，车牌完整可见
   - 调整光线条件，避免反光或过暗
   - 确保API服务正常连接（查看界面顶部API状态）

2. **多车牌模式下只识别到一个车牌？**
   - 确保图片中确实存在多个清晰可见的车牌
   - 图片质量可能影响多车牌识别效果

3. **API连接失败？**
   - 检查网络连接
   - 验证API Key和Secret Key是否正确
   - 确认百度AI开放平台账号是否有足够的调用次数

## 注意事项

- 应用需要网络连接才能进行车牌识别
- 识别结果的准确性依赖于图片质量和百度AI服务的识别能力
- 请遵守相关法律法规，仅在合法场景下使用本应用
- 识别历史数据存储在设备本地，不会上传到云端

## License

本项目采用MIT License。详情请参阅LICENSE文件。