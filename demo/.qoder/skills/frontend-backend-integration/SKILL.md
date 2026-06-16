---
name: frontend-backend-integration
description: 前后端对接技能，自动生成 API 对接代码、校验接口一致性、处理跨域与请求规范。当用户需要前后端联调、编写 fetch/axios 请求、创建 Controller 接口、排查跨域问题、校验接口参数匹配时触发。
---

# 前后端对接技能

针对 Spring Boot 后端 + HTML/JS 前端项目，提供完整的前后端对接工作流。

## 对接工作流

当用户要求前后端对接时，按以下步骤执行：

### Step 1：分析后端接口

扫描 `@RestController` 类，提取所有接口信息：

- 请求路径（`@GetMapping` / `@PostMapping` 等）
- 请求参数（`@RequestParam` / `@RequestBody` / `@PathVariable`）
- 返回类型
- 是否有 `@CrossOrigin` 注解

输出格式：
```
接口清单：
[方法] 路径 -> 返回类型
  参数: name(类型) - 说明
```

### Step 2：生成前端对接代码

根据后端接口，自动生成前端 fetch 请求代码。

**GET 请求模板：**
```javascript
function getXxx(param1, param2) {
    const params = new URLSearchParams({
        param1: param1,
        param2: param2
    });
    return fetch('/api/xxx?' + params.toString())
        .then(response => {
            if (!response.ok) throw new Error('请求失败: ' + response.status);
            return response.json(); // 或 .text() 视返回类型而定
        });
}
```

**POST 请求模板（表单参数）：**
```javascript
function postXxx(param1, param2) {
    const params = new URLSearchParams({
        param1: param1,
        param2: param2
    });
    return fetch('/api/xxx', {
        method: 'POST',
        body: params
    })
    .then(response => {
        if (!response.ok) throw new Error('请求失败: ' + response.status);
        return response.json(); // 或 .text()
    });
}
```

**POST 请求模板（JSON Body）：**
```javascript
function postXxx(data) {
    return fetch('/api/xxx', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    })
    .then(response => {
        if (!response.ok) throw new Error('请求失败: ' + response.status);
        return response.json();
    });
}
```

### Step 3：接口一致性校验

对比前后端代码，检查以下问题：

| 检查项 | 说明 |
|--------|------|
| 参数名称匹配 | 前端发送的参数名必须与后端 `@RequestParam` 名称一致 |
| 请求方法匹配 | 前端 GET/POST 必须与后端 `@GetMapping`/`@PostMapping` 对应 |
| 返回类型处理 | 前端 `.json()` 还是 `.text()` 要与后端返回类型匹配 |
| 参数编码 | 中文参数需要 `encodeURIComponent()` 编码 |
| 必填参数 | 后端 `required=true`（默认）的参数前端必须传递 |

发现不一致时，明确指出并给出修复建议。

### Step 4：跨域与请求规范检查

**跨域处理规则：**
1. 前后端同源（同协议+域名+端口）→ 无需跨域处理
2. 前后端不同源 → 后端必须添加 `@CrossOrigin` 或全局 CORS 配置
3. 推荐：使用全局 CORS 配置替代逐个注解

**全局 CORS 配置模板：**
```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("*");
    }
}
```

**请求规范：**
- GET 请求：参数通过 URL 查询字符串传递，不使用 `@RequestBody`
- POST 表单：使用 `URLSearchParams` 或 `FormData`，后端用 `@RequestParam` 接收
- POST JSON：使用 `JSON.stringify` + `Content-Type: application/json`，后端用 `@RequestBody` 接收
- 避免在 POST 请求中使用 URL 查询参数传递业务数据

## 常见问题排查

| 现象 | 原因 | 解决方案 |
|------|------|----------|
| CORS 报错 | 后端未配置跨域 | 添加 `@CrossOrigin` 或全局 CORS |
| 404 Not Found | 前端请求路径错误 | 核对后端 `@RequestMapping` 路径 |
| 400 Bad Request | 参数名不匹配或缺少必填参数 | 检查参数名和必填项 |
| 415 Unsupported Media Type | Content-Type 不匹配 | POST JSON 需设 `application/json` |
| 返回值解析失败 | `.json()` 与实际返回类型不匹配 | 字符串用 `.text()`，对象用 `.json()` |

## 对接清单

完成对接后，逐项确认：

- [ ] 后端接口路径与前端请求 URL 一致
- [ ] 请求方法（GET/POST）前后端匹配
- [ ] 参数名称与类型前后端一致
- [ ] 返回值前端正确解析（json/text）
- [ ] 跨域问题已处理
- [ ] 错误情况有前端提示
- [ ] 中文参数已编码处理
