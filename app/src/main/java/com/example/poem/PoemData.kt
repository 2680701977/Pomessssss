package com.example.poem

object PoemData {

    val poems: List<Poem> = listOf(

        Poem(
            id = "jingyesi",
            title = "静夜思",
            author = "李白",
            dynasty = "唐",
            content = "床前明月光，疑是地上霜，\n举头望明月，低头思故乡。",
            genre = "诗",
            format = "五言绝句",
            themes = listOf("月亮", "思乡"),
            levels = listOf("小学古诗"),
            notes = "疑：好像。\n举头：抬头。\n思：思念。",
            translation = "明亮的月光洒在床前，好像地上铺了一层白霜。我抬起头望着天上的明月，低下头思念起远方的故乡。",
            appreciation = "全诗只有二十个字，却把“看月”和“思乡”写得层层递进：先写月光如霜的错觉，再写抬头、低头的动作，最后落到“思故乡”。语言朴素，感情却很浓。",
            authorIntro = "李白（701—762），字太白，号青莲居士，唐代浪漫主义诗人，被称为“诗仙”。代表作有《静夜思》《望庐山瀑布》《将进酒》等。"
        ),

        Poem(
            id = "dengquequelou",
            title = "登鹳雀楼",
            author = "王之涣",
            dynasty = "唐",
            content = "白日依山尽，黄河入海流，\n欲穷千里目，更上一层楼。",
            genre = "诗",
            format = "五言绝句",
            themes = listOf("登高", "励志"),
            levels = listOf("小学古诗"),
            notes = "鹳雀楼：旧址在今山西永济。\n穷：尽，这里指看到尽头。\n千里目：指很远的地方。",
            translation = "太阳依着群山慢慢落下，黄河向着大海奔流。想要看到千里之外的风景，就要再登上一层楼。",
            appreciation = "前两句写登楼所见，气势开阔；后两句由景入理，说明“站得高才能看得远”，常被用来鼓励人不断进步。",
            authorIntro = "王之涣（688—742），唐代诗人，擅长边塞诗，代表作有《登鹳雀楼》《凉州词》。"
        ),

        Poem(
            id = "chunxiao",
            title = "春晓",
            author = "孟浩然",
            dynasty = "唐",
            content = "春眠不觉晓，处处闻啼鸟，\n夜来风雨声，花落知多少。",
            genre = "诗",
            format = "五言绝句",
            themes = listOf("春天", "惜春"),
            levels = listOf("小学古诗")
        ),

        Poem(
            id = "xiangsi",
            title = "相思",
            author = "王维",
            dynasty = "唐",
            content = "红豆生南国，春来发几枝，\n愿君多采撷，此物最相思。",
            genre = "诗",
            format = "五言绝句",
            themes = listOf("爱情", "相思"),
            levels = listOf("小学古诗")
        ),

        Poem(
            id = "wanglushanpubu",
            title = "望庐山瀑布",
            author = "李白",
            dynasty = "唐",
            content = "日照香炉生紫烟，遥看瀑布挂前川，\n飞流直下三千尺，疑是银河落九天。",
            genre = "诗",
            format = "七言绝句",
            themes = listOf("山水", "瀑布"),
            levels = listOf("小学古诗")
        ),

        Poem(
            id = "minnong",
            title = "悯农",
            author = "李绅",
            dynasty = "唐",
            content = "锄禾日当午，汗滴禾下土，\n谁知盘中餐，粒粒皆辛苦。",
            genre = "诗",
            format = "五言绝句",
            themes = listOf("劳动", "悯农"),
            levels = listOf("小学古诗")
        ),

        Poem(
            id = "shuidiaogetou",
            title = "水调歌头",
            author = "苏轼",
            dynasty = "宋",
            content = "明月几时有？把酒问青天。不知天上宫阙，今夕是何年。我欲乘风归去，又恐琼楼玉宇，高处不胜寒。起舞弄清影，何似在人间。\n转朱阁，低绮户，照无眠。不应有恨，何事长向别时圆？人有悲欢离合，月有阴晴圆缺，此事古难全。但愿人长久，千里共婵娟。",
            genre = "词",
            format = "词·水调歌头",
            themes = listOf("中秋", "思念"),
            levels = listOf("初中古诗")
        ),

        Poem(
            id = "tianjingshaqiustory",
            title = "天净沙·秋思",
            author = "马致远",
            dynasty = "元",
            content = "枯藤老树昏鸦，小桥流水人家，古道西风瘦马。夕阳西下，断肠人在天涯。",
            genre = "曲",
            format = "曲·天净沙",
            themes = listOf("羁旅", "秋天"),
            levels = listOf("初中古诗")
        )
    )
}