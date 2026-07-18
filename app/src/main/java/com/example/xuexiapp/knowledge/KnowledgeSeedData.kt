package com.example.xuexiapp.knowledge

import com.example.xuexiapp.core.database.KnowledgeItemEntity

/**
 * 知识点种子数据
 *
 * 覆盖：人教版三年级上册数学 + 苏教版三年级上册数学
 * 用于首次运行时自动填充数据库。
 *
 * ⚠️ 当前为示例数据，真实教材内容后续需录入
 */
object KnowledgeSeedData {

    val sampleData: List<KnowledgeItemEntity> by lazy {
        renjiaoGrade3Math + sujiaoGrade3Math
    }

    // ========== 人教版 · 三年级上册数学 ==========
    private val renjiaoGrade3Math = listOf(
        KnowledgeItemEntity(
            subject = "数学", grade = 3, semester = 1,
            textbookVersion = "人教版",
            unitName = "第一单元", unitOrder = 1,
            topicName = "秒的认识",
            topicContent = "• 秒是比分更小的时间单位\n• 钟面上最长最细的针是秒针\n• 秒针走1小格是1秒，走1圈是60秒\n• 1分 = 60秒",
            difficulty = "基础"
        ),
        KnowledgeItemEntity(
            subject = "数学", grade = 3, semester = 1,
            textbookVersion = "人教版",
            unitName = "第一单元", unitOrder = 1,
            topicName = "时间的计算",
            topicContent = "• 时间单位换算：1时 = 60分，1分 = 60秒\n• 计算经过时间：结束时刻 - 开始时刻\n• 例：8:00到8:45经过了45分钟",
            difficulty = "中等"
        ),
        KnowledgeItemEntity(
            subject = "数学", grade = 3, semester = 1,
            textbookVersion = "人教版",
            unitName = "第二单元", unitOrder = 2,
            topicName = "两位数加两位数",
            topicContent = "• 口算方法：十位加十位，个位加个位\n• 例：35 + 28 = (30+20) + (5+8) = 50 + 13 = 63\n• 个位相加满10要向十位进1",
            difficulty = "基础"
        ),
        KnowledgeItemEntity(
            subject = "数学", grade = 3, semester = 1,
            textbookVersion = "人教版",
            unitName = "第二单元", unitOrder = 2,
            topicName = "几百几十加减几百几十",
            topicContent = "• 转化为两位数加减法计算\n• 例：320 + 180，想：32个十 + 18个十 = 50个十 = 500\n• 笔算时注意相同数位对齐",
            difficulty = "中等"
        ),
        KnowledgeItemEntity(
            subject = "数学", grade = 3, semester = 1,
            textbookVersion = "人教版",
            unitName = "第三单元", unitOrder = 3,
            topicName = "毫米、分米的认识",
            topicContent = "• 1厘米 = 10毫米（mm）\n• 1分米（dm）= 10厘米\n• 1米 = 10分米 = 100厘米\n• 生活中：身份证厚度约1mm，手掌宽约1dm",
            difficulty = "基础"
        ),
        KnowledgeItemEntity(
            subject = "数学", grade = 3, semester = 1,
            textbookVersion = "人教版",
            unitName = "第四单元", unitOrder = 4,
            topicName = "万以内的加法（进位）",
            topicContent = "• 相同数位对齐，从个位加起\n• 哪一位满十，向前一位进1\n• 例：368 + 257 = 625\n  个位：8+7=15，写5进1\n  十位：6+5+1=12，写2进1\n  百位：3+2+1=6",
            difficulty = "中等"
        ),
        KnowledgeItemEntity(
            subject = "数学", grade = 3, semester = 1,
            textbookVersion = "人教版",
            unitName = "第四单元", unitOrder = 4,
            topicName = "万以内的减法（退位）",
            topicContent = "• 相同数位对齐，从个位减起\n• 哪一位不够减，从前一位退1当10\n• 例：403 - 158 = 245\n  个位：3不够减8，从十位退1\n  十位：0被借变-1，从百位退1",
            difficulty = "拔高"
        )
    )

    // ========== 苏教版 · 三年级上册数学 ==========
    private val sujiaoGrade3Math = listOf(
        KnowledgeItemEntity(
            subject = "数学", grade = 3, semester = 1,
            textbookVersion = "苏教版",
            unitName = "第一单元", unitOrder = 1,
            topicName = "整十、整百数乘一位数",
            topicContent = "• 先用0前面的数相乘，再在积的末尾添0\n• 例：20×3 = 60（2×3=6，末尾添1个0）\n• 例：300×4 = 1200（3×4=12，末尾添2个0）",
            difficulty = "基础"
        ),
        KnowledgeItemEntity(
            subject = "数学", grade = 3, semester = 1,
            textbookVersion = "苏教版",
            unitName = "第一单元", unitOrder = 1,
            topicName = "两三位数乘一位数（进位）",
            topicContent = "• 哪一位上乘得的积满十，向前一位进几\n• 例：48×7 = 336\n  个位：8×7=56，写6进5\n  十位：4×7+5=33，写3进3\n• 进位数要写小一点，不要忘记加",
            difficulty = "中等"
        ),
        KnowledgeItemEntity(
            subject = "数学", grade = 3, semester = 1,
            textbookVersion = "苏教版",
            unitName = "第二单元", unitOrder = 2,
            topicName = "千克的认识",
            topicContent = "• 千克（kg）是常用的质量单位\n• 1千克 = 1000克\n• 生活中：2袋食盐约重1千克",
            difficulty = "基础"
        ),
        KnowledgeItemEntity(
            subject = "数学", grade = 3, semester = 1,
            textbookVersion = "苏教版",
            unitName = "第二单元", unitOrder = 2,
            topicName = "克的认识",
            topicContent = "• 克（g）是比较小的质量单位\n• 1枚2分硬币约重1克\n• 1千克 = 1000克",
            difficulty = "基础"
        ),
        KnowledgeItemEntity(
            subject = "数学", grade = 3, semester = 1,
            textbookVersion = "苏教版",
            unitName = "第三单元", unitOrder = 3,
            topicName = "长方形和正方形的特征",
            topicContent = "• 长方形：对边相等，4个直角\n• 正方形：4条边都相等，4个直角\n• 正方形是特殊的长方形",
            difficulty = "基础"
        ),
        KnowledgeItemEntity(
            subject = "数学", grade = 3, semester = 1,
            textbookVersion = "苏教版",
            unitName = "第三单元", unitOrder = 3,
            topicName = "周长的认识与计算",
            topicContent = "• 周长：封闭图形一周的长度\n• 长方形周长 = (长 + 宽) × 2\n• 正方形周长 = 边长 × 4",
            difficulty = "中等"
        ),
        KnowledgeItemEntity(
            subject = "数学", grade = 3, semester = 1,
            textbookVersion = "苏教版",
            unitName = "第四单元", unitOrder = 4,
            topicName = "整十整百数除以一位数",
            topicContent = "• 先用0前面的数除以除数，再在商的末尾添0\n• 例：60÷2 = 30（6÷2=3，末尾添1个0）\n• 例：800÷4 = 200（8÷4=2，末尾添2个0）",
            difficulty = "基础"
        ),
        KnowledgeItemEntity(
            subject = "数学", grade = 3, semester = 1,
            textbookVersion = "苏教版",
            unitName = "第四单元", unitOrder = 4,
            topicName = "两三位数除以一位数",
            topicContent = "• 从被除数的高位除起\n• 除到哪一位商就写在那一位上\n• 每次除后余下的数要比除数小",
            difficulty = "中等"
        )
    )
}
