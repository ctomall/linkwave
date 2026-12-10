package im.linkwave.app.data

data class ChatRow(
    val name: String,
    val preview: String,
    val time: String,
    val unread: Int = 0,
)

data class Message(
    val text: String,
    val mine: Boolean,
    val time: String,
    val voice: String? = null,
    val file: String? = null,
)

data class CallRow(val name: String, val kind: String, val time: String, val missed: Boolean = false)

data class StatusRow(val name: String, val ago: String, val text: String)

data class DeviceRow(val name: String, val place: String, val current: Boolean = false)

object Mock {
    val chats = listOf(
        ChatRow("林知夏", "Q3 产品规划评审会议纪要已经发你邮箱…", "14:32", 2),
        ChatRow("陈默", "下午三点半在 4 楼玻璃房对一下新版…", "13:15", 0),
        ChatRow("周予安", "周末去那家新开的日料店吗？听说海鲜很新鲜", "11:40", 0),
        ChatRow("苏念", "设计规范里的圆角参数我更新到 Figma 了", "10:08", 1),
        ChatRow("陆景行", "好的，那我明天一早把合同盖章扫描件发过去", "昨天", 0),
        ChatRow("许清欢", "刚才路过楼下咖啡店，顺手帮你带了一杯", "昨天", 0),
        ChatRow("顾星河", "测试环境已经部署完毕，随时可以开始回归", "周三", 0),
        ChatRow("沈听白", "下周出差深圳的机票和酒店我已经统一订好", "周二", 0),
        ChatRow("孟雨", "周四", "合同附件我已经签好扫描了", 0),
        ChatRow("白卓", "周四", "下周的行程表发你邮箱了", 0),
        ChatRow("郑宁", "周三", "谢谢你帮忙对接，改天请你吃饭", 0),
        ChatRow("宋时微", "谢谢！那份行业调研报告对我帮助非常大", "周一", 0),
    )

    val messages = listOf(
        Message("早安，昨晚桌面端升级后我重新扫了码，现在配对状态显示端到端加密已连接。", false, "09:16"),
        Message("收到，我这边也看到你的 MacBook Pro 出现在已连接列表里了，指纹是 LW-8842。", true, "09:19"),
        Message("语音消息", false, "09:22", voice = "0:24"),
        Message("另外下午两点产品和研发的评审会，需要我提前把最近三天的未读讨论整理成待办吗？", false, "09:24"),
        Message("可以，待会用 AI 速览直接导出一份三点摘要发群里就行。", true, "09:28"),
        Message("Q4_加密协议_v2.4.pdf", false, "09:35", file = "2.4 MB · PDF 文档"),
        Message("先看下第 3 页的密钥轮换周期，没问题我就按这个版本发。", false, "09:35"),
        Message("好的，我看完直接批注回复你。", true, "09:41"),
    )

    val calls = listOf(
        CallRow("林知夏", "语音通话 · 04:12", "14:02"),
        CallRow("陈默", "未接来电", "11:38", missed = true),
        CallRow("周予安", "语音通话 · 02:05", "昨天"),
        CallRow("苏念", "视频通话 · 18:42", "昨天"),
        CallRow("陆景行", "未接来电", "周三", missed = true),
        CallRow("许清欢", "语音通话 · 07:30", "周二"),
    )

    val statuses = listOf(
        StatusRow("林知夏", "12 分钟前", "在上海出差，顺手拍了几张外滩的清晨。"),
        StatusRow("陈默", "1 小时前", "刚跑完 5 公里，配速比上周快了 20 秒。"),
        StatusRow("周予安", "2 小时前", "今天把这季度的复盘文档整理完了。"),
        StatusRow("苏念", "今天 09:30", "新买的相机到了，周末去拍秋天。"),
    )

    val devices = listOf(
        DeviceRow("MacBook Pro · 办公室", "上海 · 刚刚活跃", current = true),
        DeviceRow("iPad Pro · 书房", "上海 · 2 小时前"),
        DeviceRow("Mac Studio · 家中", "杭州 · 昨天 21:15"),
    )
}
