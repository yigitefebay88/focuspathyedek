package com.focuspath.app.util

object AppStrings {

    private val STRINGS_PART1: Map<String, Map<String, String>> by lazy { mapOf(

        "signedInAs" to mapOf(
            "tr" to "Bağlı: ", "en" to "Signed in: ", "es" to "Conectado: ",
            "de" to "Angemeldet: ", "fr" to "Connecté : ", "it" to "Connesso: ",
            "pt" to "Conectado: ", "ru" to "Вход: ", "ar" to "متصل: ",
            "zh" to "已登录：", "ja" to "ログイン中：", "ko" to "로그인: ",
            "hi" to "लॉगिन: ", "nl" to "Aangemeld: ", "pl" to "Zalogowany: "
        ),

        "tasks" to mapOf(
            "tr" to "Görevler", "en" to "Tasks", "es" to "Tareas",
            "de" to "Aufgaben", "fr" to "Tâches", "it" to "Attività",
            "pt" to "Tarefas", "ru" to "Задачи", "ar" to "المهام",
            "zh" to "任务", "ja" to "タスク", "ko" to "작업",
            "hi" to "कार्य", "nl" to "Taken", "pl" to "Zadania"
        ),

        "ai" to mapOf(
            "tr" to "Yapay Zeka", "en" to "AI Core", "es" to "IA",
            "de" to "KI", "fr" to "IA", "it" to "IA",
            "pt" to "IA", "ru" to "ИИ", "ar" to "الذكاء الاصطناعي",
            "zh" to "AI核心", "ja" to "AIコア", "ko" to "AI 코어",
            "hi" to "एआई कोर", "nl" to "AI", "pl" to "AI"
        ),

        "cal" to mapOf(
            "tr" to "Takvim", "en" to "Calendar", "es" to "Calendario",
            "de" to "Kalender", "fr" to "Calendrier", "it" to "Calendario",
            "pt" to "Calendário", "ru" to "Календарь", "ar" to "التقويم",
            "zh" to "日历", "ja" to "カレンダー", "ko" to "달력",
            "hi" to "कैलेंडर", "nl" to "Agenda", "pl" to "Kalendarz"
        ),

        "water" to mapOf(
            "tr" to "Su", "en" to "Water", "es" to "Agua",
            "de" to "Wasser", "fr" to "Eau", "it" to "Acqua",
            "pt" to "Água", "ru" to "Вода", "ar" to "ماء",
            "zh" to "饮水", "ja" to "水分", "ko" to "물",
            "hi" to "पानी", "nl" to "Water", "pl" to "Woda"
        ),

        "add" to mapOf(
            "tr" to "Yeni Görev Ekle...", "en" to "New Task...", "es" to "Nueva tarea...",
            "de" to "Neue Aufgabe...", "fr" to "Nouvelle tâche...", "it" to "Nuova attività...",
            "pt" to "Nova tarefa...", "ru" to "Новая задача...", "ar" to "مهمة جديدة...",
            "zh" to "新建任务...", "ja" to "新しいタスク...", "ko" to "새 작업...",
            "hi" to "नया कार्य...", "nl" to "Nieuwe taak...", "pl" to "Nowe zadanie..."
        ),

        "noteHint" to mapOf(
            "tr" to "Not ekle...", "en" to "Add details...", "es" to "Añadir detalles...",
            "de" to "Details hinzufügen...", "fr" to "Ajouter des détails...", "it" to "Aggiungi dettagli...",
            "pt" to "Adicionar detalhes...", "ru" to "Добавить детали...", "ar" to "إضافة تفاصيل...",
            "zh" to "添加详情...", "ja" to "詳細を追加...", "ko" to "세부사항 추가...",
            "hi" to "विवरण जोड़ें...", "nl" to "Details toevoegen...", "pl" to "Dodaj szczegóły..."
        ),

        "search" to mapOf(
            "tr" to "Görevlerde ara...", "en" to "Search tasks...", "es" to "Buscar tareas...",
            "de" to "Aufgaben suchen...", "fr" to "Rechercher...", "it" to "Cerca attività...",
            "pt" to "Pesquisar tarefas...", "ru" to "Поиск задач...", "ar" to "البحث عن المهام...",
            "zh" to "搜索任务...", "ja" to "タスクを検索...", "ko" to "작업 검색...",
            "hi" to "कार्य खोजें...", "nl" to "Taken zoeken...", "pl" to "Szukaj zadań..."
        ),

        "all" to mapOf(
            "tr" to "Tümü", "en" to "All", "es" to "Todo",
            "de" to "Alle", "fr" to "Tout", "it" to "Tutto",
            "pt" to "Tudo", "ru" to "Все", "ar" to "الكل",
            "zh" to "全部", "ja" to "すべて", "ko" to "전체",
            "hi" to "सभी", "nl" to "Alle", "pl" to "Wszystko"
        ),

        "active" to mapOf(
            "tr" to "Aktif", "en" to "Active", "es" to "Activo",
            "de" to "Aktiv", "fr" to "Actif", "it" to "Attivo",
            "pt" to "Ativo", "ru" to "Активные", "ar" to "نشط",
            "zh" to "活跃", "ja" to "アクティブ", "ko" to "활성",
            "hi" to "सक्रिय", "nl" to "Actief", "pl" to "Aktywne"
        ),

        "completed" to mapOf(
            "tr" to "Tamamlanan", "en" to "Done", "es" to "Hecho",
            "de" to "Erledigt", "fr" to "Terminé", "it" to "Fatto",
            "pt" to "Concluído", "ru" to "Завершённые", "ar" to "مكتمل",
            "zh" to "已完成", "ja" to "完了", "ko" to "완료",
            "hi" to "पूर्ण", "nl" to "Klaar", "pl" to "Ukończone"
        ),

        "empty" to mapOf(
            "tr" to "Terminalde görev bulunamadı.", "en" to "No tasks found in terminal.", "es" to "No se encontraron tareas.",
            "de" to "Keine Aufgaben gefunden.", "fr" to "Aucune tâche trouvée.", "it" to "Nessuna attività trovata.",
            "pt" to "Nenhuma tarefa encontrada.", "ru" to "Задач не найдено.", "ar" to "لا توجد مهام.",
            "zh" to "未找到任务。", "ja" to "タスクが見つかりません。", "ko" to "작업이 없습니다.",
            "hi" to "कोई कार्य नहीं मिला।", "nl" to "Geen taken gevonden.", "pl" to "Brak zadań."
        ),

        "emptyChat" to mapOf(
            "tr" to "YimeBot aktif. Soru sorun.", "en" to "YimeBot ready. Ask anything.", "es" to "YimeBot listo.",
            "de" to "YimeBot bereit.", "fr" to "YimeBot prêt.", "it" to "YimeBot pronto.",
            "pt" to "YimeBot pronto.", "ru" to "YimeBot готов.", "ar" to "YimeBot جاهز.",
            "zh" to "YimeBot已就绪。", "ja" to "YimeBot準備完了。", "ko" to "YimeBot 준비 완료.",
            "hi" to "YimeBot तैयार है।", "nl" to "YimeBot klaar.", "pl" to "YimeBot gotowy."
        ),

        "bot" to mapOf(
            "tr" to "YimeBot'a Sor", "en" to "Command AI...", "es" to "Comandar IA...",
            "de" to "KI befragen...", "fr" to "Commander l'IA...", "it" to "Comanda IA...",
            "pt" to "Comandar IA...", "ru" to "Спросить ИИ...", "ar" to "اسأل الذكاء الاصطناعي...",
            "zh" to "指令AI...", "ja" to "AIに質問...", "ko" to "AI 명령...",
            "hi" to "AI को आदेश दें...", "nl" to "AI aanspreken...", "pl" to "Zapytaj AI..."
        ),

        "typing" to mapOf(
            "tr" to "YimeBot hesaplıyor...", "en" to "YimeBot is computing...", "es" to "YimeBot calculando...",
            "de" to "YimeBot rechnet...", "fr" to "YimeBot calcule...", "it" to "YimeBot calcola...",
            "pt" to "YimeBot calculando...", "ru" to "YimeBot вычисляет...", "ar" to "YimeBot يحسب...",
            "zh" to "YimeBot计算中...", "ja" to "YimeBot計算中...", "ko" to "YimeBot 계산 중...",
            "hi" to "YimeBot गणना कर रहा है...", "nl" to "YimeBot bereent...", "pl" to "YimeBot oblicza..."
        ),

        "modeTimer" to mapOf(
            "tr" to "Kronometre", "en" to "Stopwatch", "es" to "Cronómetro",
            "de" to "Stoppuhr", "fr" to "Chronomètre", "it" to "Cronometro",
            "pt" to "Cronômetro", "ru" to "Секундомер", "ar" to "ساعة الإيقاف",
            "zh" to "秒表", "ja" to "ストップウォッチ", "ko" to "스톱워치",
            "hi" to "स्टॉपवॉच", "nl" to "Stopwatch", "pl" to "Stoper"
        ),

        "modePomo" to mapOf(
            "tr" to "Pomodoro", "en" to "Pomodoro", "es" to "Pomodoro",
            "de" to "Pomodoro", "fr" to "Pomodoro", "it" to "Pomodoro",
            "pt" to "Pomodoro", "ru" to "Помодоро", "ar" to "بومودورو",
            "zh" to "番茄钟", "ja" to "ポモドーロ", "ko" to "포모도로",
            "hi" to "पोमोडोरो", "nl" to "Pomodoro", "pl" to "Pomodoro"
        ),

        "start" to mapOf(
            "tr" to "BAŞLAT", "en" to "START", "es" to "INICIAR",
            "de" to "START", "fr" to "DÉMARRER", "it" to "AVVIA",
            "pt" to "INICIAR", "ru" to "СТАРТ", "ar" to "ابدأ",
            "zh" to "开始", "ja" to "開始", "ko" to "시작",
            "hi" to "शुरू", "nl" to "START", "pl" to "START"
        ),

        "stop" to mapOf(
            "tr" to "DURDUR", "en" to "PAUSE", "es" to "PAUSA",
            "de" to "PAUSE", "fr" to "PAUSE", "it" to "PAUSA",
            "pt" to "PAUSAR", "ru" to "ПАУЗА", "ar" to "إيقاف مؤقت",
            "zh" to "暂停", "ja" to "一時停止", "ko" to "일시정지",
            "hi" to "रोकें", "nl" to "PAUZE", "pl" to "PAUZA"
        ),

        "quick1" to mapOf(
            "tr" to "💡 Günü Planla", "en" to "💡 Optimize Day", "es" to "💡 Optimizar día",
            "de" to "💡 Tag optimieren", "fr" to "💡 Optimiser journée", "it" to "💡 Ottimizza giornata",
            "pt" to "💡 Otimizar dia", "ru" to "💡 Оптимизировать день", "ar" to "💡 تحسين اليوم",
            "zh" to "💡 优化一天", "ja" to "💡 一日を最適化", "ko" to "💡 하루 최적화",
            "hi" to "💡 दिन अनुकूलित करें", "nl" to "💡 Dag optimaliseren", "pl" to "💡 Optymalizuj dzień"
        ),

        "quick2" to mapOf(
            "tr" to "🚀 Kod İyileştir", "en" to "🚀 Code Refactor", "es" to "🚀 Refactorizar código",
            "de" to "🚀 Code refaktorieren", "fr" to "🚀 Refactoriser le code", "it" to "🚀 Refactoring codice",
            "pt" to "🚀 Refatorar código", "ru" to "🚀 Рефакторинг кода", "ar" to "🚀 إعادة هيكلة الكود",
            "zh" to "🚀 代码重构", "ja" to "🚀 コードリファクタ", "ko" to "🚀 코드 리팩터",
            "hi" to "🚀 कोड रिफैक्टर", "nl" to "🚀 Code refactoren", "pl" to "🚀 Refaktoryzuj kod"
        ),

        "hello" to mapOf(
            "tr" to "Sistem çevrimiçi.", "en" to "System online.", "es" to "Sistema en línea.",
            "de" to "System online.", "fr" to "Système en ligne.", "it" to "Sistema online.",
            "pt" to "Sistema online.", "ru" to "Система онлайн.", "ar" to "النظام متصل.",
            "zh" to "系统在线。", "ja" to "システムオンライン。", "ko" to "시스템 온라인.",
            "hi" to "सिस्टम ऑनलाइन।", "nl" to "Systeem online.", "pl" to "System online."
        ),

        "morningTitle" to mapOf(
            "tr" to "🌅 Günaydın", "en" to "🌅 Good Morning", "es" to "🌅 Buenos días",
            "de" to "🌅 Guten Morgen", "fr" to "🌅 Bonjour", "it" to "🌅 Buongiorno",
            "pt" to "🌅 Bom dia", "ru" to "🌅 Доброе утро", "ar" to "🌅 صباح الخير",
            "zh" to "🌅 早上好", "ja" to "🌅 おはよう", "ko" to "🌅 좋은 아침",
            "hi" to "🌅 सुप्रभात", "nl" to "🌅 Goedemorgen", "pl" to "🌅 Dzień dobry"
        ),

        "afternoonTitle" to mapOf(
            "tr" to "☀️ İyi Günler", "en" to "☀️ Good Afternoon", "es" to "☀️ Buenas tardes",
            "de" to "☀️ Guten Tag", "fr" to "☀️ Bon après-midi", "it" to "☀️ Buon pomeriggio",
            "pt" to "☀️ Boa tarde", "ru" to "☀️ Добрый день", "ar" to "☀️ مساء الخير",
            "zh" to "☀️ 下午好", "ja" to "☀️ こんにちは", "ko" to "☀️ 좋은 오후",
            "hi" to "☀️ शुभ अपराह्न", "nl" to "☀️ Goedemiddag", "pl" to "☀️ Dzień dobry"
        ),

        "eveningTitle" to mapOf(
            "tr" to "🌙 İyi Akşamlar", "en" to "☀️ Good Evening", "es" to "🌙 Buenas noches",
            "de" to "🌙 Guten Abend", "fr" to "🌙 Bonsoir", "it" to "🌙 Buonasera",
            "pt" to "🌙 Boa noite", "ru" to "🌙 Добрый вечер", "ar" to "🌙 مساء الخير",
            "zh" to "🌙 晚上好", "ja" to "🌙 こんばんは", "ko" to "🌙 좋은 저녁",
            "hi" to "🌙 शुभ संध्या", "nl" to "🌙 Goedenavond", "pl" to "🌙 Dobry wieczór"
        ),

        "nightTitle" to mapOf(
            "tr" to "🌑 İyi Geceler", "en" to "🌑 Good Night", "es" to "🌑 Buenas noches",
            "de" to "🌑 Gute Nacht", "fr" to "🌑 Bonne nuit", "it" to "🌑 Buonanotte",
            "pt" to "🌑 Boa noite", "ru" to "🌑 Спокойной ночи", "ar" to "🌑 تصبح على خير",
            "zh" to "🌑 晚安", "ja" to "🌑 おやすみ", "ko" to "🌑 안녕히 주무세요",
            "hi" to "🌑 शुभ रात्रि", "nl" to "🌑 Goedenacht", "pl" to "🌑 Dobranoc"
        ),

        "quote" to mapOf(
            "tr" to "Disiplin, hedefler ile başarı arasındaki köprüdür.",
            "en" to "Discipline is the bridge between goals and accomplishment.",
            "es" to "La disciplina es el puente entre las metas y el logro.",
            "de" to "Disziplin ist die Brücke zwischen Zielen und Erfolg.",
            "fr" to "La discipline est le pont entre les objectifs et l'accomplissement.",
            "it" to "La disciplina è il ponte tra gli obiettivi e il successo.",
            "pt" to "A disciplina é a ponte entre metas e realizações.",
            "ru" to "Дисциплина — мост между целями и достижениями.",
            "ar" to "الانضباط هو الجسر بين الأهداف والإنجاز.",
            "zh" to "自律是目标与成就之间的桥梁。",
            "ja" to "規律は目標と達成の間の橋である。",
            "ko" to "훈련은 목표와 성취 사이의 다리이다.",
            "hi" to "अनुशासन लक्ष्यों और उपलब्धियों के बीच का पुल है।",
            "nl" to "Discipline is de brug tussen doelen en prestaties.",
            "pl" to "Dyscyplina to most między celami a osiągnięciami."
        ),

        "clearDone" to mapOf(
            "tr" to "Temizle", "en" to "Clear Done", "es" to "Limpiar terminadas",
            "de" to "Erledigte löschen", "fr" to "Effacer terminé", "it" to "Cancella completati",
            "pt" to "Limpar concluídas", "ru" to "Очистить завершённые", "ar" to "مسح المكتملة",
            "zh" to "清除已完成", "ja" to "完了を削除", "ko" to "완료 삭제",
            "hi" to "पूर्ण हटाएं", "nl" to "Klaar wissen", "pl" to "Wyczyść ukończone"
        ),

        "statsTotal" to mapOf(
            "tr" to "Toplam", "en" to "Total", "es" to "Total",
            "de" to "Gesamt", "fr" to "Total", "it" to "Totale",
            "pt" to "Total", "ru" to "Всего", "ar" to "المجموع",
            "zh" to "总计", "ja" to "合計", "ko" to "총계",
            "hi" to "कुल", "nl" to "Totaal", "pl" to "Razem"
        ),

        "statsDone" to mapOf(
            "tr" to "Biten", "en" to "Done", "es" to "Hecho",
            "de" to "Erledigt", "fr" to "Terminé", "it" to "Fatto",
            "pt" to "Concluído", "ru" to "Завершено", "ar" to "مكتمل",
            "zh" to "完成", "ja" to "完了", "ko" to "완료",
            "hi" to "पूर्ण", "nl" to "Klaar", "pl" to "Ukończone"
        ),

        "productivityTitle" to mapOf(
            "tr" to "📈 Üretkenlik Merkezi", "en" to "📈 Productivity Core", "es" to "📈 Productividad",
            "de" to "📈 Produktivität", "fr" to "📈 Productivité", "it" to "📈 Produttività",
            "pt" to "📈 Produtividade", "ru" to "📈 Продуктивность", "ar" to "📈 الإنتاجية",
            "zh" to "📈 生产力", "ja" to "📈 生産性", "ko" to "📈 생산성",
            "hi" to "📈 उत्पादकता", "nl" to "📈 Productiviteit", "pl" to "📈 Produktywność"
        ),

        "last12Months" to mapOf(
            "tr" to "Aktivite", "en" to "Activity", "es" to "Actividad",
            "de" to "Aktivität", "fr" to "Activité", "it" to "Attività",
            "pt" to "Atividade", "ru" to "Активность", "ar" to "النشاط",
            "zh" to "活动", "ja" to "アクティビティ", "ko" to "활동",
            "hi" to "गतिविधि", "nl" to "Activiteit", "pl" to "Aktywność"
        ),

        "categorySplit" to mapOf(
            "tr" to "Dağılım", "en" to "Distribution", "es" to "Distribución",
            "de" to "Verteilung", "fr" to "Répartition", "it" to "Distribuzione",
            "pt" to "Distribuição", "ru" to "Распределение", "ar" to "التوزيع",
            "zh" to "分布", "ja" to "分布", "ko" to "분포",
            "hi" to "वितरण", "nl" to "Verdeling", "pl" to "Rozkład"
        ),

        "settings" to mapOf(
            "tr" to "Ayarlar", "en" to "Settings", "es" to "Ajustes",
            "de" to "Einstellungen", "fr" to "Paramètres", "it" to "Impostazioni",
            "pt" to "Configurações", "ru" to "Настройки", "ar" to "الإعدادات",
            "zh" to "设置", "ja" to "設定", "ko" to "설정",
            "hi" to "सेटिंग्स", "nl" to "Instellingen", "pl" to "Ustawienia"
        ),

        "appearance" to mapOf(
            "tr" to "Sistem Görünümü", "en" to "System Appearance", "es" to "Apariencia",
            "de" to "Erscheinungsbild", "fr" to "Apparence", "it" to "Aspetto",
            "pt" to "Aparência", "ru" to "Внешний вид", "ar" to "المظهر",
            "zh" to "外观", "ja" to "外観", "ko" to "외관",
            "hi" to "रूप", "nl" to "Weergave", "pl" to "Wygląd"
        ),

        "account" to mapOf(
            "tr" to "Kullanıcı Hesabı", "en" to "User Account", "es" to "Cuenta",
            "de" to "Benutzerkonto", "fr" to "Compte", "it" to "Account",
            "pt" to "Conta", "ru" to "Аккаунт", "ar" to "الحساب",
            "zh" to "账户", "ja" to "アカウント", "ko" to "계정",
            "hi" to "खाता", "nl" to "Account", "pl" to "Konto"
        ),

        "data" to mapOf(
            "tr" to "Veri ve Depolama", "en" to "Data & Storage", "es" to "Datos",
            "de" to "Daten & Speicher", "fr" to "Données", "it" to "Dati",
            "pt" to "Dados", "ru" to "Данные", "ar" to "البيانات",
            "zh" to "数据", "ja" to "データ", "ko" to "데이터",
            "hi" to "डेटा", "nl" to "Gegevens", "pl" to "Dane"
        ),

        "about" to mapOf(
            "tr" to "Terminal Bilgisi", "en" to "Terminal Intel", "es" to "Acerca de",
            "de" to "Info", "fr" to "À propos", "it" to "Info",
            "pt" to "Sobre", "ru" to "О приложении", "ar" to "حول",
            "zh" to "关于", "ja" to "情報", "ko" to "정보",
            "hi" to "परिचय", "nl" to "Info", "pl" to "O aplikacji"
        ),

        "vibe" to mapOf(
            "tr" to "Titreşim Geri Bildirimi", "en" to "Haptic Feedback", "es" to "Respuesta háptica",
            "de" to "Haptisches Feedback", "fr" to "Retour haptique", "it" to "Feedback aptico",
            "pt" to "Feedback háptico", "ru" to "Тактильная отдача", "ar" to "اهتزاز",
            "zh" to "触觉反馈", "ja" to "ハプティックフィードバック", "ko" to "햅틱 피드백",
            "hi" to "हैप्टिक फीडबैक", "nl" to "Haptische feedback", "pl" to "Odpowiedź haptyczna"
        ),

        "langLabel" to mapOf(
            "tr" to "Görüntüleme Dili", "en" to "Display Language", "es" to "Idioma",
            "de" to "Anzeigesprache", "fr" to "Langue", "it" to "Lingua",
            "pt" to "Idioma", "ru" to "Язык", "ar" to "اللغة",
            "zh" to "显示语言", "ja" to "表示言語", "ko" to "표시 언어",
            "hi" to "प्रदर्शन भाषा", "nl" to "Weergavetaal", "pl" to "Język"
        ),

        "themeLabel" to mapOf(
            "tr" to "Terminal Modu", "en" to "Terminal Vibe", "es" to "Tema",
            "de" to "Terminal-Modus", "fr" to "Thème", "it" to "Tema",
            "pt" to "Tema", "ru" to "Тема", "ar" to "السمة",
            "zh" to "主题", "ja" to "テーマ", "ko" to "테마",
            "hi" to "थीम", "nl" to "Thema", "pl" to "Motyw"
        ),

        "logout" to mapOf(
            "tr" to "Bağlantıyı Kes", "en" to "Disconnect Session", "es" to "Cerrar sesión",
            "de" to "Sitzung trennen", "fr" to "Déconnecter", "it" to "Disconnetti",
            "pt" to "Desconectar", "ru" to "Выйти", "ar" to "تسجيل الخروج",
            "zh" to "断开连接", "ja" to "切断", "ko" to "연결 해제",
            "hi" to "सत्र बंद करें", "nl" to "Verbinding verbreken", "pl" to "Rozłącz"
        ),

        "login" to mapOf(
            "tr" to "Sisteme Bağlan", "en" to "Initialize Session", "es" to "Iniciar sesión",
            "de" to "Sitzung starten", "fr" to "Se connecter", "it" to "Avvia sessione",
            "pt" to "Iniciar sessão", "ru" to "Подключиться", "ar" to "تسجيل الدخول",
            "zh" to "初始化会话", "ja" to "セッション開始", "ko" to "세션 시작",
            "hi" to "सत्र प्रारंभ करें", "nl" to "Sessie starten", "pl" to "Połącz"
        ),

        "clearAll" to mapOf(
            "tr" to "Veritabanını Sıfırla", "en" to "Wipe Database", "es" to "Borrar base de datos",
            "de" to "Datenbank löschen", "fr" to "Effacer la base de données", "it" to "Cancella database",
            "pt" to "Apagar banco de dados", "ru" to "Очистить базу данных", "ar" to "مسح قاعدة البيانات",
            "zh" to "清除数据库", "ja" to "データベースを消去", "ko" to "데이터베이스 삭제",
            "hi" to "डेटाबेस मिटाएं", "nl" to "Database wissen", "pl" to "Wyczyść bazę danych"
        ),

        "version" to mapOf(
            "tr" to "Versiyon: 1.0.4-beta", "en" to "Build Version: 1.0.4-beta", "es" to "Versión: 1.0.4-beta",
            "de" to "Version: 1.0.4-beta", "fr" to "Version : 1.0.4-beta", "it" to "Versione: 1.0.4-beta",
            "pt" to "Versão: 1.0.4-beta", "ru" to "Версия: 1.0.4-beta", "ar" to "الإصدار: 1.0.4-beta",
            "zh" to "版本：1.0.4-beta", "ja" to "バージョン: 1.0.4-beta", "ko" to "버전: 1.0.4-beta",
            "hi" to "संस्करण: 1.0.4-beta", "nl" to "Versie: 1.0.4-beta", "pl" to "Wersja: 1.0.4-beta"
        ),

        "premiumTitle" to mapOf(
            "tr" to "FocusPath Premium", "en" to "FocusPath Premium", "es" to "FocusPath Premium",
            "de" to "FocusPath Premium", "fr" to "FocusPath Premium", "it" to "FocusPath Premium",
            "pt" to "FocusPath Premium", "ru" to "FocusPath Premium", "ar" to "FocusPath Premium",
            "zh" to "FocusPath Premium", "ja" to "FocusPath Premium", "ko" to "FocusPath Premium",
            "hi" to "FocusPath Premium", "nl" to "FocusPath Premium", "pl" to "FocusPath Premium"
        ),

        "premiumDesc" to mapOf(
            "tr" to "Reklamları kaldırır, mini oyunlara ve özel özelliklere erişim sağlar.",
            "en" to "Removes ads, grants access to mini-games and exclusive features.",
            "es" to "Elimina anuncios y desbloquea minijuegos.",
            "de" to "Entfernt Werbung und freischaltet Mini-Spiele.",
            "fr" to "Supprime les pubs et débloque les mini-jeux.",
            "it" to "Rimuove annunci e sblocca mini-giochi.",
            "pt" to "Remove anúncios e desbloqueia mini-jogos.",
            "ru" to "Убирает рекламу и открывает мини-игры.",
            "ar" to "يزيل الإعلانات ويفتح الألعاب المصغرة.",
            "zh" to "移除广告，解锁小游戏。",
            "ja" to "広告を削除し、ミニゲームを解放。",
            "ko" to "광고 제거, 미니게임 잠금 해제.",
            "hi" to "विज्ञापन हटाता है, मिनी-गेम खोलता है।",
            "nl" to "Verwijdert advertenties, ontgrendelt mini-games.",
            "pl" to "Usuwa reklamy i odblokowuje mini-gry."
        ),

        "upgrade" to mapOf(
            "tr" to "Hemen Yükselt", "en" to "Upgrade Now", "es" to "Actualizar",
            "de" to "Jetzt upgraden", "fr" to "Mettre à niveau", "it" to "Aggiorna ora",
            "pt" to "Atualizar agora", "ru" to "Обновить сейчас", "ar" to "الترقية الآن",
            "zh" to "立即升级", "ja" to "今すぐアップグレード", "ko" to "지금 업그레이드",
            "hi" to "अभी अपग्रेड करें", "nl" to "Nu upgraden", "pl" to "Ulepsz teraz"
        ),

        "premiumActive" to mapOf(
            "tr" to "Premium Aktif ⚡", "en" to "Premium Active ⚡", "es" to "Premium Activo ⚡",
            "de" to "Premium Aktiv ⚡", "fr" to "Premium Actif ⚡", "it" to "Premium Attivo ⚡",
            "pt" to "Premium Ativo ⚡", "ru" to "Premium Активен ⚡", "ar" to "Premium نشط ⚡",
            "zh" to "Premium 已激活 ⚡", "ja" to "Premium アクティブ ⚡", "ko" to "Premium 활성 ⚡",
            "hi" to "Premium सक्रिय ⚡", "nl" to "Premium Actief ⚡", "pl" to "Premium Aktywny ⚡"
        ),

        "leaderboard" to mapOf(
            "tr" to "LİDERLİK_TABLOSU", "en" to "GLOBAL_LEADERBOARD", "es" to "TABLA_DE_POSICIONES",
            "de" to "GLOBAL_BESTENLISTE", "fr" to "CLASSEMENT_GLOBAL", "it" to "CLASSIFICA_GLOBALE",
            "pt" to "RANKING_GLOBAL", "ru" to "ГЛОБАЛЬНЫЙ_РЕЙТИНГ", "ar" to "المتصدرون_العالميون",
            "zh" to "全球排行榜", "ja" to "グローバル_ランキング", "ko" to "글로벌_리더보드",
            "hi" to "वैश्विक_लीडरबोर्ड", "nl" to "GLOBALE_LEIDERBORD", "pl" to "RANKING_GLOBALNY"
        ),

        "office" to mapOf(
            "tr" to "Ofis", "en" to "Office", "es" to "Oficina",
            "de" to "Büro", "fr" to "Bureau", "it" to "Ufficio",
            "pt" to "Escritório", "ru" to "Офис", "ar" to "المكتب",
            "zh" to "办公室", "ja" to "オフィス", "ko" to "오피스",
            "hi" to "कार्यालय", "nl" to "Kantoor", "pl" to "Biuro"
        ),

        "home" to mapOf(
            "tr" to "Ana Sayfa", "en" to "Home", "es" to "Inicio",
            "de" to "Start", "fr" to "Accueil", "it" to "Home",
            "pt" to "Início", "ru" to "Главная", "ar" to "الرئيسية",
            "zh" to "主页", "ja" to "ホーム", "ko" to "홈",
            "hi" to "होम", "nl" to "Start", "pl" to "Strona główna"
        ),

        "games" to mapOf(
            "tr" to "Oyunlar", "en" to "Games", "es" to "Juegos",
            "de" to "Spiele", "fr" to "Jeux", "it" to "Giochi",
            "pt" to "Jogos", "ru" to "Игры", "ar" to "ألعاب",
            "zh" to "游戏", "ja" to "ゲーム", "ko" to "게임",
            "hi" to "खेल", "nl" to "Spellen", "pl" to "Gry"
        ),

        "clearChat" to mapOf(
            "tr" to "Geçmişi Sil", "en" to "Clear History", "es" to "Borrar historial",
            "de" to "Verlauf löschen", "fr" to "Effacer l'historique", "it" to "Cancella cronologia",
            "pt" to "Limpar histórico", "ru" to "Очистить историю", "ar" to "مسح السجل",
            "zh" to "清除历史", "ja" to "履歴を削除", "ko" to "기록 삭제",
            "hi" to "इतिहास मिटाएं", "nl" to "Geschiedenis wissen", "pl" to "Wyczyść historię"
        ),

        "freeRewards" to mapOf(
            "tr" to "🔥 BEDAVA ÖDÜL KAZAN", "en" to "🔥 FREE REWARDS", "es" to "🔥 RECOMPENSAS GRATIS",
            "de" to "🔥 KOSTENLOSE BELONHUNG", "fr" to "🔥 RÉCOMPENSES GRATUITES", "it" to "🔥 RICOMPENSE GRATIS",
            "pt" to "🔥 RECOMPENSAS GRÁTIS", "ru" to "🔥 БЕСПЛАТНЫЕ НАГРАДЫ", "ar" to "🔥 مكافآت مجانية",
            "zh" to "🔥 免费奖励", "ja" to "🔥 無料報酬", "ko" to "🔥 무료 보상",
            "hi" to "🔥 मुफ्त पुरस्कार", "nl" to "🔥 GRATIS BELONING", "pl" to "🔥 DARMOWE NAGRODY"
        ),

        "watchEarnDesc" to mapOf(
            "tr" to "Kısa bir video izleyerek anında +50 Jetton ve +20 XP kazan!",
            "en" to "Watch a short video to earn +50 Coins & +20 XP instantly!",
            "es" to "¡Mira un video corto y gana +50 Monedas y +20 XP al instante!",
            "de" to "Schaue ein kurzes Video und verdiene +50 Münzen & +20 XP!",
            "fr" to "Regardez une courte vidéo pour gagner +50 Pièces et +20 XP !",
            "it" to "Guarda un breve video per guadagnare +50 Monete e +20 XP!",
            "pt" to "Assista a um vídeo curto e ganhe +50 Moedas e +20 XP!",
            "ru" to "Посмотрите короткое видео и получите +50 Монет и +20 XP!",
            "ar" to "شاهد فيديو قصير واربح +50 عملة و +20 XP فورًا!",
            "zh" to "观看短视频即可获得+50金币和+20 XP！",
            "ja" to "短い動画を見て+50コインと+20 XPを即座に獲得！",
            "ko" to "짧은 동영상을 보고 +50 코인과 +20 XP를 즉시 획득하세요!",
            "hi" to "एक छोटा वीडियो देखें और तुरंत +50 सिक्के और +20 XP पाएं!",
            "nl" to "Bekijk een korte video en verdien +50 Munten en +20 XP!",
            "pl" to "Obejrzyj krótki film i zdobądź +50 Monet i +20 XP!"
        ),

        "rewardsSuccess" to mapOf(
            "tr" to "Başarılı! Ödüller hesabınıza eklendi.", "en" to "Success! Rewards added.", "es" to "¡Éxito! Recompensas añadidas.",
            "de" to "Erfolg! Belohnungen hinzugefügt.", "fr" to "Succès ! Récompenses ajoutées.", "it" to "Successo! Ricompense aggiunte.",
            "pt" to "Sucesso! Recompensas adicionadas.", "ru" to "Успех! Награды добавлены.", "ar" to "نجاح! تمت إضافة المكافآت.",
            "zh" to "成功！奖励已添加。", "ja" to "成功！報酬が追加されました。", "ko" to "성공! 보상이 추가되었습니다.",
            "hi" to "सफल! पुरस्कार जोड़े गए।", "nl" to "Succes! Beloningen toegevoegd.", "pl" to "Sukces! Nagrody dodane."
        ),

        "watchEarn" to mapOf(
            "tr" to "İzle & Kazan", "en" to "Watch & Earn", "es" to "Ver y Ganar",
            "de" to "Ansehen & Verdienen", "fr" to "Regarder & Gagner", "it" to "Guarda & Guadagna",
            "pt" to "Assistir & Ganhar", "ru" to "Смотреть и Зарабатывать", "ar" to "شاهد واربح",
            "zh" to "观看并赚取", "ja" to "見て獲得", "ko" to "보고 획득",
            "hi" to "देखें और कमाएं", "nl" to "Kijk & Verdien", "pl" to "Oglądaj i Zdobywaj"
        ),

        "notifSound" to mapOf(
            "tr" to "BİLDİRİM VE SES", "en" to "NOTIFICATIONS & SOUND", "es" to "NOTIFICACIONES Y SONIDO",
            "de" to "BENACHRICHTIGUNGEN & TON", "fr" to "NOTIFICATIONS & SON", "it" to "NOTIFICHE & AUDIO",
            "pt" to "NOTIFICAÇÕES & SOM", "ru" to "УВЕДОМЛЕНИЯ И ЗВУК", "ar" to "الإشعارات والصوت",
            "zh" to "通知和声音", "ja" to "通知とサウンド", "ko" to "알림 및 소리",
            "hi" to "सूचनाएं और ध्वनि", "nl" to "MELDINGEN & GELUID", "pl" to "POWIADOMIENIA I DŹWIĘK"
        ),

        "endSessionNotif" to mapOf(
            "tr" to "Seans Bitiş Bildirimi", "en" to "End Session Notification", "es" to "Notificación de fin de sesión",
            "de" to "Sitzungsende-Benachrichtigung", "fr" to "Notification de fin de session", "it" to "Notifica fine sessione",
            "pt" to "Notificação de fim de sessão", "ru" to "Уведомление о завершении сессии", "ar" to "إشعار انتهاء الجلسة",
            "zh" to "会话结束通知", "ja" to "セッション終了通知", "ko" to "세션 종료 알림",
            "hi" to "सत्र समाप्ति सूचना", "nl" to "Einde sessie melding", "pl" to "Powiadomienie o zakończeniu sesji"
        ),

        "dailyReminder" to mapOf(
            "tr" to "Günlük Hatırlatma", "en" to "Daily Reminder", "es" to "Recordatorio Diario",
            "de" to "Tägliche Erinnerung", "fr" to "Rappel Quotidien", "it" to "Promemoria Giornaliero",
            "pt" to "Lembrete Diário", "ru" to "Ежедневное напоминание", "ar" to "تذكير يومي",
            "zh" to "每日提醒", "ja" to "毎日のリマインダー", "ko" to "매일 알림",
            "hi" to "दैनिक अनुस्मारक", "nl" to "Dagelijkse herinnering", "pl" to "Codzienne przypomnienie"
        ),

        "dailyReminderDesc" to mapOf(
            "tr" to "Her gün seçtiğin saatte seni uygulamaya davet ederiz", "en" to "We invite you back to the app every day at your chosen time", "es" to "Te invitamos a la app cada día a la hora que elijas",
            "de" to "Wir laden dich jeden Tag zur gewählten Zeit in die App ein", "fr" to "Nous t'invitons chaque jour à l'heure choisie", "it" to "Ti invitiamo ogni giorno all'ora che scegli",
            "pt" to "Convidamos você todos os dias no horário escolhido", "ru" to "Мы приглашаем вас в приложение каждый день в выбранное время", "ar" to "ندعوك إلى التطبيق كل يوم في الوقت الذي تختاره",
            "zh" to "每天在你选择的时间邀请你回到应用", "ja" to "毎日選んだ時刻にアプリへお誘いします", "ko" to "매일 선택한 시간에 앱으로 초대합니다",
            "hi" to "हर दिन आपके चुने समय पर ऐप में आमंत्रित करते हैं", "nl" to "We nodigen je elke dag uit op je gekozen tijd", "pl" to "Codziennie zapraszamy Cię do aplikacji o wybranej godzinie"
        ),

        "reminderTime" to mapOf(
            "tr" to "Hatırlatma Saati", "en" to "Reminder Time", "es" to "Hora del Recordatorio",
            "de" to "Erinnerungszeit", "fr" to "Heure du rappel", "it" to "Ora del promemoria",
            "pt" to "Hora do lembrete", "ru" to "Время напоминания", "ar" to "وقت التذكير",
            "zh" to "提醒时间", "ja" to "リマインダー時刻", "ko" to "알림 시간",
            "hi" to "अनुस्मारक समय", "nl" to "Herinneringstijd", "pl" to "Godzina przypomnienia"
        ),

        "autoDnd" to mapOf(
            "tr" to "Otomatik Rahatsız Etmeyin", "en" to "Auto Do Not Disturb", "es" to "No Molestar Automático",
            "de" to "Auto Nicht Stören", "fr" to "Ne Pas Déranger Auto", "it" to "Non Disturbare Auto",
            "pt" to "Não Perturbar Automático", "ru" to "Авто Не беспокоить", "ar" to "عدم الإزعاج التلقائي",
            "zh" to "自动免打扰", "ja" to "自動おやすみモード", "ko" to "자동 방해 금지",
            "hi" to "ऑटो डिस्टर्ब न करें", "nl" to "Auto Niet Storen", "pl" to "Auto Nie Przeszkadzać"
        ),

        "autoDndDesc" to mapOf(
            "tr" to "Odaklanınca modu otomatik aç", "en" to "Enable DND when focus starts", "es" to "Activar No Molestar al enfocar",
            "de" to "DND beim Fokus aktivieren", "fr" to "Activer NPD pendant la concentration", "it" to "Attiva ND durante la concentrazione",
            "pt" to "Ativar NP ao focar", "ru" to "Включать НБ при фокусе", "ar" to "تفعيل عدم الإزعاج عند التركيز",
            "zh" to "专注时自动开启免打扰", "ja" to "集中時にDNDを有効化", "ko" to "집중 시 방해 금지 활성화",
            "hi" to "ध्यान केंद्रित करते समय DND सक्षम करें", "nl" to "DND inschakelen bij focus", "pl" to "Włącz NP podczas koncentracji"
        ),

        "ambientSounds" to mapOf(
            "tr" to "AMBİYANS SESLERİ (DÖNGÜ)", "en" to "AMBIENT SOUNDS (LOOP)", "es" to "SONIDOS AMBIENTALES (BUCLE)",
            "de" to "AMBIENT-GERÄUSCHE (SCHLEIFE)", "fr" to "SONS D'AMBIANCE (BOUCLE)", "it" to "SUONI AMBIENTALI (CICLO)",
            "pt" to "SONS AMBIENTAIS (LOOP)", "ru" to "ФОНОВЫЕ ЗВУКИ (ПОВТОР)", "ar" to "أصوات محيطة (تكرار)",
            "zh" to "环境音（循环）", "ja" to "環境音（ループ）", "ko" to "환경 소리 (반복)",
            "hi" to "परिवेश ध्वनि (लूप)", "nl" to "AMBIANTE GELUIDEN (LUS)", "pl" to "DŹWIĘKI TŁA (PĘTLA)"
        ),

        "ambientRain" to mapOf(
            "tr" to "Ambiyans Yağmuru", "en" to "Ambient Rain", "es" to "Lluvia Ambiental",
            "de" to "Ambient-Regen", "fr" to "Pluie d'ambiance", "it" to "Pioggia ambientale",
            "pt" to "Chuva Ambiental", "ru" to "Фоновый дождь", "ar" to "مطر محيط",
            "zh" to "环境雨声", "ja" to "環境雨音", "ko" to "환경 빗소리",
            "hi" to "परिवेश वर्षा", "nl" to "Ambiante Regen", "pl" to "Dźwięk deszczu"
        ),

        "ambientRainDesc" to mapOf(
            "tr" to "Odaklanırken yağmur sesi çalar", "en" to "Plays rain sound during focus", "es" to "Reproduce sonido de lluvia al enfocar",
            "de" to "Spielt Regengeräusch beim Fokus", "fr" to "Joue le son de la pluie pendant la concentration", "it" to "Riproduce suono della pioggia durante la concentrazione",
            "pt" to "Reproduz som de chuva ao focar", "ru" to "Звук дождя во время фокуса", "ar" to "يشغل صوت المطر أثناء التركيز",
            "zh" to "专注时播放雨声", "ja" to "集中中に雨音を再生", "ko" to "집중 중 빗소리 재생",
            "hi" to "ध्यान के दौरान बारिश की आवाज़ चलाएं", "nl" to "Speelt regengeluid bij focus", "pl" to "Odtwarza dźwięk deszczu podczas koncentracji"
        ),

        "ambientFireplace" to mapOf(
            "tr" to "Ambiyans Şöminesi", "en" to "Ambient Fireplace", "es" to "Chimenea Ambiental",
            "de" to "Ambient-Kamin", "fr" to "Cheminée d'ambiance", "it" to "Camino ambientale",
            "pt" to "Lareira Ambiental", "ru" to "Фоновый камин", "ar" to "مدفأة محيطة",
            "zh" to "环境壁炉", "ja" to "環境暖炉", "ko" to "환경 벽난로",
            "hi" to "परिवेश अग्निकुंड", "nl" to "Ambiante Haard", "pl" to "Ognisko tła"
        ),

        "ambientFireplaceDesc" to mapOf(
            "tr" to "Odaklanırken çıtırtı sesi çalar", "en" to "Plays crackling sound during focus", "es" to "Reproduce sonido crepitante al enfocar",
            "de" to "Spielt Knistergeräusch beim Fokus", "fr" to "Joue le son crépitant pendant la concentration", "it" to "Riproduce suono scoppiettante durante la concentrazione",
            "pt" to "Reproduz som de crepitar ao focar", "ru" to "Звук потрескивания во время фокуса", "ar" to "يشغل صوت طقطقة أثناء التركيز",
            "zh" to "专注时播放噼啪声", "ja" to "集中中にパチパチ音を再生", "ko" to "집집 중 타닥타닥 소리 재생",
            "hi" to "ध्यान के दौरान चटचट आवाज़ चलाएं", "nl" to "Speelt knapperend geluid bij focus", "pl" to "Odtwarza dźwięk trzaskania podczas koncentracji"
        ),

        "alarmVolume" to mapOf(
            "tr" to "Alarm Ses Seviyesi: ", "en" to "Alarm Volume: ", "es" to "Volumen de Alarma: ",
            "de" to "Weckerlautstärke: ", "fr" to "Volume d'alarme : ", "it" to "Volume allarme: ",
            "pt" to "Volume do Alarme: ", "ru" to "Громкость будильника: ", "ar" to "مستوى صوت المنبه: ",
            "zh" to "闹钟音量：", "ja" to "アラーム音量: ", "ko" to "알람 볼륨: ",
            "hi" to "अलार्म वॉल्यूम: ", "nl" to "Alarmvolume: ", "pl" to "Głośność alarmu: "
        ),

        "alarmSound" to mapOf(
            "tr" to "Alarm Sesi", "en" to "Alarm Sound", "es" to "Sonido de Alarma",
            "de" to "Weckerton", "fr" to "Son d'alarme", "it" to "Suono allarme",
            "pt" to "Som do Alarme", "ru" to "Звук будильника", "ar" to "صوت المنبه",
            "zh" to "闹钟声音", "ja" to "アラーム音", "ko" to "알람 소리",
            "hi" to "अलार्म ध्वनि", "nl" to "Alarmgeluid", "pl" to "Dźwięk alarmu"
        ),

        "healthWellness" to mapOf(
            "tr" to "SAĞLIK VE YAŞAM", "en" to "HEALTH & WELLNESS", "es" to "SALUD Y BIENESTAR",
            "de" to "GESUNDHEIT & WOHLBEFINDEN", "fr" to "SANTÉ & BIEN-ÊTRE", "it" to "SALUTE & BENESSERE",
            "pt" to "SAÚDE & BEM-ESTAR", "ru" to "ЗДОРОВЬЕ И БЛАГОПОЛУЧИЕ", "ar" to "الصحة والرفاهية",
            "zh" to "健康与养生", "ja" to "健康とウェルネス", "ko" to "건강과 웰니스",
            "hi" to "स्वास्थ्य और कल्याण", "nl" to "GEZONDHEID & WELZIJN", "pl" to "ZDROWIE I DOBROSTAN"
        ),

        "waterReminder" to mapOf(
            "tr" to "Su İçme Hatırlatıcısı", "en" to "Water Reminder", "es" to "Recordatorio de Agua",
            "de" to "Wasser-Erinnerung", "fr" to "Rappel d'eau", "it" to "Promemoria acqua",
            "pt" to "Lembrete de Água", "ru" to "Напоминание о воде", "ar" to "تذكير شرب الماء",
            "zh" to "饮水提醒", "ja" to "水分補給リマインダー", "ko" to "물 마시기 알림",
            "hi" to "पानी रिमाइंडर", "nl" to "Waterherinnering", "pl" to "Przypomnienie o wodzie"
        ),

        "waterReminderDesc" to mapOf(
            "tr" to "Su içmek için bildirim al", "en" to "Get notified to stay hydrated", "es" to "Recibe notificaciones para mantenerte hidratado",
            "de" to "Benachrichtigung erhalten, um hydriert zu bleiben", "fr" to "Recevez des notifications pour rester hydraté", "it" to "Ricevi notifiche per restare idratato",
            "pt" to "Receba notificações para se manter hidratado", "ru" to "Получайте уведомления, чтобы оставаться гидратированным", "ar" to "احصل على إشعارات للبقاء رطبًا",
            "zh" to "获取通知以保持水分", "ja" to "水分補給の通知を受け取る", "ko" to "수분 섭취 알림 받기",
            "hi" to "हाइड्रेटेड रहने के लिए सूचना पाएं", "nl" to "Krijg meldingen om gehydrateerd te blijven", "pl" to "Otrzymuj powiadomienia, aby pozostać nawodnionym"
        ),

        "reminderInterval" to mapOf(
            "tr" to "Hatırlatma Aralığı: ", "en" to "Reminder Interval: ", "es" to "Intervalo de Recordatorio: ",
            "de" to "Erinnerungsintervall: ", "fr" to "Intervalle de rappel : ", "it" to "Intervallo promemoria: ",
            "pt" to "Intervalo de Lembrete: ", "ru" to "Интервал напоминания: ", "ar" to "فاصل التذكير: ",
            "zh" to "提醒间隔：", "ja" to "リマインダー間隔: ", "ko" to "알림 간격: ",
            "hi" to "रिमाइंडर अंतराल: ", "nl" to "Herinneringsinterval: ", "pl" to "Interwał przypomnień: "
        ),

        "hours" to mapOf(
            "tr" to "saat", "en" to "hours", "es" to "horas",
            "de" to "Stunden", "fr" to "heures", "it" to "ore",
            "pt" to "horas", "ru" to "часов", "ar" to "ساعات",
            "zh" to "小时", "ja" to "時間", "ko" to "시간",
            "hi" to "घंटे", "nl" to "uur", "pl" to "godzin"
        ),

        "change" to mapOf(
            "tr" to "Değiştir", "en" to "Change", "es" to "Cambiar",
            "de" to "Ändern", "fr" to "Changer", "it" to "Cambia",
            "pt" to "Alterar", "ru" to "Изменить", "ar" to "تغيير",
            "zh" to "更改", "ja" to "変更", "ko" to "변경",
            "hi" to "बदलें", "nl" to "Wijzigen", "pl" to "Zmień"
        ),

        "aiInsights" to mapOf(
            "tr" to "AI ve Akıllı Öngörüler", "en" to "AI & Smart Insights", "es" to "IA e Información Inteligente",
            "de" to "KI & Smarte Einblicke", "fr" to "IA et Analyses Intelligentes", "it" to "IA e Informazioni Intelligenti",
            "pt" to "IA e Insights Inteligentes", "ru" to "ИИ и Умные Аналитики", "ar" to "الذكاء الاصطناعي والرؤى الذكية",
            "zh" to "AI与智能洞察", "ja" to "AIとスマートインサイト", "ko" to "AI와 스마트 인사이트",
            "hi" to "एआई और स्मार्ट अंतर्दृष्टि", "nl" to "AI & Slimme Inzichten", "pl" to "AI i Inteligentne Wnioski"
        ),

        "smartBreak" to mapOf(
            "tr" to "Akıllı Mola Tavsiyesi:", "en" to "Smart Break Suggestion:", "es" to "Sugerencia de Pausa Inteligente:",
            "de" to "Smarte Pausen-Empfehlung:", "fr" to "Suggestion de Pause Intelligente :", "it" to "Suggerimento Pausa Intelligente:",
            "pt" to "Sugestão de Pausa Inteligente:", "ru" to "Умная Рекомендация Перерыва:", "ar" to "اقتراح استراحة ذكية:",
            "zh" to "智能休息建议：", "ja" to "スマート休憩提案:", "ko" to "스마트 휴식 제안:",
            "hi" to "स्मार्ट ब्रेक सुझाव:", "nl" to "Slimme Pauze Suggestie:", "pl" to "Sugestia Inteligentnej Przerwy:"
        ),

        "distractionAnalysis" to mapOf(
            "tr" to "Dikkat Dağıtıcı Analizi", "en" to "Distraction Analysis", "es" to "Análisis de Distracciones",
            "de" to "Ablenkungsanalyse", "fr" to "Analyse des Distractions", "it" to "Analisi Distrazioni",
            "pt" to "Análise de Distrações", "ru" to "Анализ Отвлечений", "ar" to "تحليل المشتتات",
            "zh" to "干扰分析", "ja" to "気散らし分析", "ko" to "주의산만 분석",
            "hi" to "विकर्षण विश्लेषण", "nl" to "Afleiding Analyse", "pl" to "Analiza Rozpraszaczy"
        ),

        "analyzeDistractions" to mapOf(
            "tr" to "Dikkat Analizi", "en" to "Analyze Distractions", "es" to "Analizar Distracciones",
            "de" to "Ablenkungen analysieren", "fr" to "Analyser les Distractions", "it" to "Analizza Distrazioni",
            "pt" to "Analisar Distrações", "ru" to "Анализировать Отвлечения", "ar" to "تحليل المشتتات",
            "zh" to "分析干扰", "ja" to "気散らしを分析", "ko" to "주의산만 분석",
            "hi" to "विकर्षण विश्लेषण करें", "nl" to "Afleidingen Analyseren", "pl" to "Analizuj Rozpraszacze"
        ),

        "weeklyReport" to mapOf(
            "tr" to "Haftalık Rapor", "en" to "Weekly Report", "es" to "Informe Semanal",
            "de" to "Wochenbericht", "fr" to "Rapport Hebdomadaire", "it" to "Report Settimanale",
            "pt" to "Relatório Semanal", "ru" to "Еженедельный Отчёт", "ar" to "تقرير أسبوعي",
            "zh" to "周报", "ja" to "週次レポート", "ko" to "주간 보고서",
            "hi" to "साप्ताहिक रिपोर्ट", "nl" to "Weekrapport", "pl" to "Raport Tygodniowy"
        ),

        "logDistractions" to mapOf(
            "tr" to "AI ipuçları için dikkat dağıtıcıları kaydedin.", "en" to "Log distractions to get AI tips.", "es" to "Registra distracciones para obtener consejos de IA.",
            "de" to "Ablenkungen protokollieren für KI-Tipps.", "fr" to "Enregistrez les distractions pour des conseils IA.", "it" to "Registra distrazioni per consigli IA.",
            "pt" to "Registre distrações para dicas de IA.", "ru" to "Записывайте отвлечения для советов ИИ.", "ar" to "سجل المشتتات للحصول على نصائح الذكاء الاصطناعي.",
            "zh" to "记录干扰以获取AI提示。", "ja" to "AIのヒントを得るために気散らしを記録。", "ko" to "AI 팁을 받기 위해 주의산만을 기록하세요.",
            "hi" to "एआई सुझाव पाने के लिए विकर्षण लॉग करें।", "nl" to "Log afleidingen voor AI-tips.", "pl" to "Loguj rozpraszacze, aby otrzymać wskazówki AI."
        ),

        "fullName" to mapOf(
            "tr" to "Ad Soyad", "en" to "Full Name", "es" to "Nombre completo",
            "de" to "Vollständiger Name", "fr" to "Nom complet", "it" to "Nome completo",
            "pt" to "Nome completo", "ru" to "Полное имя", "ar" to "الاسم الكامل",
            "zh" to "全名", "ja" to "氏名", "ko" to "전체 이름",
            "hi" to "पूरा नाम", "nl" to "Volledige naam", "pl" to "Imię i nazwisko"
        ),

        "editName" to mapOf(
            "tr" to "Adı Düzenle", "en" to "Edit Name", "es" to "Editar nombre",
            "de" to "Name bearbeiten", "fr" to "Modifier le nom", "it" to "Modifica nome",
            "pt" to "Editar nome", "ru" to "Изменить имя", "ar" to "تحرير الاسم",
            "zh" to "编辑名称", "ja" to "名前編集", "ko" to "이름 편집",
            "hi" to "नाम संपादित करें", "nl" to "Naam wijzigen", "pl" to "Edytuj imię"
        ),

        "addHabit" to mapOf(
            "tr" to "Alışkanlık Ekle", "en" to "Add Habit", "es" to "Añadir hábito",
            "de" to "Gewohnheit hinzufügen", "fr" to "Ajouter une habitude", "it" to "Aggiungi abitudine",
            "pt" to "Adicionar hábito", "ru" to "Добавить привычку", "ar" to "إضافة عادة",
            "zh" to "添加习惯", "ja" to "習慣を追加", "ko" to "습관 추가",
            "hi" to "आदत जोड़ें", "nl" to "Gewoonte toevoegen", "pl" to "Dodaj nawyk"
        ),

        "deleteHabitQ" to mapOf(
            "tr" to "Alışkanlığı Sil?", "en" to "Delete Habit?", "es" to "¿Eliminar hábito?",
            "de" to "Gewohnheit löschen?", "fr" to "Supprimer l'habitude ?", "it" to "Eliminare abitudine?",
            "pt" to "Excluir hábito?", "ru" to "Удалить привычку?", "ar" to "حذف العادة؟",
            "zh" to "删除习惯？", "ja" to "習慣を削除？", "ko" to "습관 삭제?",
            "hi" to "आदत हटाएं?", "nl" to "Gewoonte verwijderen?", "pl" to "Usunąć nawyk?"
        ),

        "joinSession" to mapOf(
            "tr" to "AKTİF OTURUMA KATIL", "en" to "JOIN ACTIVE SESSION", "es" to "UNIRSE A SESIÓN ACTIVA",
            "de" to "AKTIVER SITZUNG BEITRETEN", "fr" to "REJOINDRE LA SESSION ACTIVE", "it" to "UNISCITI ALLA SESSIONE ATTIVA",
            "pt" to "ENTRAR NA SESSÃO ATIVA", "ru" to "ПРИСОЕДИНИТЬСЯ К СЕССИИ", "ar" to "انضم للجلسة النشطة",
            "zh" to "加入活跃会话", "ja" to "アクティブセッションに参加", "ko" to "활성 세션 참여",
            "hi" to "सक्रिय सत्र में शामिल हों", "nl" to "DEELNEMEN AAN ACTIEVE SESSIE", "pl" to "DOŁĄCZ DO SESJI"
        ),

        "setBtn" to mapOf(
            "tr" to "Ayarla", "en" to "Set", "es" to "Configurar",
            "de" to "Festlegen", "fr" to "Définir", "it" to "Imposta",
            "pt" to "Definir", "ru" to "Установить", "ar" to "تعيين",
            "zh" to "设置", "ja" to "設定", "ko" to "설정",
            "hi" to "सेट करें", "nl" to "Instellen", "pl" to "Ustaw"
        ),

        "intervalLabel" to mapOf(
            "tr" to "Aralık: ", "en" to "Interval: ", "es" to "Intervalo: ",
            "de" to "Intervall: ", "fr" to "Intervalle : ", "it" to "Intervallo: ",
            "pt" to "Intervalo: ", "ru" to "Интервал: ", "ar" to "الفاصل: ",
            "zh" to "间隔：", "ja" to "間隔: ", "ko" to "간격: ",
            "hi" to "अंतराल: ", "nl" to "Interval: ", "pl" to "Interwał: "
        ),

        "disconnectShort" to mapOf(
            "tr" to "BAĞI KOPAR", "en" to "DISCONNECT", "es" to "DESCONECTAR",
            "de" to "TRENNEN", "fr" to "DÉCONNECTER", "it" to "DISCONNETTI",
            "pt" to "DESCONECTAR", "ru" to "ОТКЛЮЧИТЬ", "ar" to "قطع الاتصال",
            "zh" to "断开", "ja" to "切断", "ko" to "연결 해제",
            "hi" to "वियोजित करें", "nl" to "VERBREKEN", "pl" to "ROZŁĄCZ"
        ),

        "failed" to mapOf(
            "tr" to "BAŞARISIZ", "en" to "FAILED", "es" to "FALLIDO",
            "de" to "FEHLGESCHLAGEN", "fr" to "ÉCHEC", "it" to "FALLITO",
            "pt" to "FALHOU", "ru" to "ОШИБКА", "ar" to "فشل",
            "zh" to "失败", "ja" to "失敗", "ko" to "실패",
            "hi" to "विफल", "nl" to "MISLUKT", "pl" to "NIEUDANE"
        ),

        "titleLabel" to mapOf(
            "tr" to "Başlık", "en" to "Title", "es" to "Título",
            "de" to "Titel", "fr" to "Titre", "it" to "Titolo",
            "pt" to "Título", "ru" to "Заголовок", "ar" to "العنوان",
            "zh" to "标题", "ja" to "タイトル", "ko" to "제목",
            "hi" to "शीर्षक", "nl" to "Titel", "pl" to "Tytuł"
        ),

        "cupsToday" to mapOf(
            "tr" to "Bugünkü Bardak", "en" to "Cups Today", "es" to "Vasos hoy",
            "de" to "Beute Tassen", "fr" to "Tasses aujourd'hui", "it" to "Tazze oggi",
            "pt" to "Copos hoje", "ru" to "Стаканов сегодня", "ar" to "أكواب اليوم",
            "zh" to "今日杯数", "ja" to "今日のコップ", "ko" to "오늘 잔",
            "hi" to "आज के कप", "nl" to "Glazen vandaag", "pl" to "Kubki dziś"
        ),

        "limitReached" to mapOf(
            "tr" to "Bugünlük sınır doldu! Yarın tekrar bekleriz.", "en" to "Today's limit reached! Come back tomorrow.", "es" to "¡Límite de hoy alcanzado! Vuelve mañana.",
            "de" to "Heutiges Limit erreicht! Komm morgen wieder.", "fr" to "Limite du jour atteinte ! Revenez demain.", "it" to "Limite di oggi raggiunto! Torna domani.",
            "pt" to "Limite de hoje atingido! Volte amanhã.", "ru" to "Дневной лимит достигнут! Возвращайтесь завтра.", "ar" to "تم الوصول لحد اليوم! عُد غداً.",
            "zh" to "今日已达上限！明天再来。", "ja" to "今日の上限に達しました！明日また。", "ko" to "오늘 한도 도달! 내일 다시.",
            "hi" to "आज की सीमा पूरी! कल आएं।", "nl" to "Daglimiet bereikt! Kom morgen terug.", "pl" to "Dzienny limit osiągnięty! Wróć jutro."
        ),

        "claimedReward" to mapOf(
            "tr" to "Bugünün ödülünü aldın! Yarın tekrar gel.", "en" to "You have claimed today's reward! Come back tomorrow.", "es" to "¡Has reclamado la recompensa de hoy! Vuelve mañana.",
            "de" to "Du hast die heutige Belohnung erhalten! Komm morgen wieder.", "fr" to "Vous avez réclamé la récompense d'aujourd'hui ! Revenez demain.", "it" to "Hai reclamato la ricompensa di oggi! Torna domani.",
            "pt" to "Você resgatou a recompensa de hoje! Volte amanhã.", "ru" to "Вы получили сегодняшнюю награду! Возвращайтесь завтра.", "ar" to "لقد استلمت مكافأة اليوم! عُد غداً.",
            "zh" to "您已领取今日奖励！明天再来。", "ja" to "今日の報酬を受け取りました！明日また。", "ko" to "오늘 보상을 수령했습니다! 내일 다시.",
            "hi" to "आपने आज का पुरस्कार प्राप्त कर लिया! कल आएं।", "nl" to "Je hebt de beloning van vandaag geclaimd! Kom morgen terug.", "pl" to "Odebrałeś nagrodę na dziś! Wróć jutro."
        ),

        "coinsLabel" to mapOf(
            "tr" to "Coin", "en" to "Coins", "es" to "Monedas",
            "de" to "Münzen", "fr" to "Pièces", "it" to "Monete",
            "pt" to "Moedas", "ru" to "Монеты", "ar" to "عملات",
            "zh" to "金币", "ja" to "コイン", "ko" to "코인",
            "hi" to "सिक्के", "nl" to "Munten", "pl" to "Monety"
        ),

        "adhdTools" to mapOf(
            "tr" to "DEHB ARAÇLARI", "en" to "ADHD TOOLS", "es" to "HERRAMIENTAS TDAH",
            "de" to "ADHS-WERKZEUGE", "fr" to "OUTILS TDAH", "it" to "STRUMENTI ADHD",
            "pt" to "FERRAMENTAS TDAH", "ru" to "ИНСТРУМЕНТЫ СДВГ", "ar" to "أدوات اضطراب فرط الحركة",
            "zh" to "ADHD工具", "ja" to "ADHDツール", "ko" to "ADHD 도구",
            "hi" to "ADHD उपकरण", "nl" to "ADHD HULPMIDDELEN", "pl" to "NARZĘDZIA ADHD"
        ),

        "dopamineMenu" to mapOf(
            "tr" to "DOPAMİN MENÜSÜ", "en" to "DOPAMINE MENU", "es" to "MENÚ DE DOPAMINA",
            "de" to "DOPAMIN-MENÜ", "fr" to "MENU DOPAMINE", "it" to "MENU DOPAMINA",
            "pt" to "MENU DE DOPAMINA", "ru" to "МЕНЮ ДОФАМИНА", "ar" to "قائمة الدوبامين",
            "zh" to "多巴胺菜单", "ja" to "ドーパミンメニュー", "ko" to "도파민 메뉴",
            "hi" to "डोपामाइन मेनू", "nl" to "DOPAMINE MENU", "pl" to "MENU DOPAMINY"
        ),

        "stopBtn" to mapOf(
            "tr" to "DURDUR", "en" to "STOP", "es" to "DETENER",
            "de" to "STOPP", "fr" to "ARRÊTER", "it" to "FERMA",
            "pt" to "PARAR", "ru" to "СТОП", "ar" to "إيقاف",
            "zh" to "停止", "ja" to "停止", "ko" to "정지",
            "hi" to "रोकें", "nl" to "STOP", "pl" to "ZATRZYMAJ"
        ),

        "canDoBetter" to mapOf(
            "tr" to "Daha iyi olabilirsin. ✨", "en" to "You can do better. ✨", "es" to "Puedes hacerlo mejor. ✨",
            "de" to "Du kannst besser. ✨", "fr" to "Tu peux mieux faire. ✨", "it" to "Puoi fare di meglio. ✨",
            "pt" to "Pode fazer melhor. ✨", "ru" to "Можешь лучше. ✨", "ar" to "يمكنك تحسين. ✨",
            "zh" to "你可以做得更好。✨", "ja" to "もっとできるよ。✨", "ko" to "더 잘할 수 있어. ✨",
            "hi" to "आप बेहतर कर सकते हैं। ✨", "nl" to "Je kunt beter. ✨", "pl" to "Możesz lepiej. ✨"
        ),

        "focusGames" to mapOf(
            "tr" to "DİKKAT OYUNLARI", "en" to "FOCUS GAMES", "es" to "JUEGOS DE ENFOQUE",
            "de" to "FOKUS-SPIELE", "fr" to "JEUX DE CONCENTRATION", "it" to "GIOCHI DI CONCENTRAZIONE",
            "pt" to "JOGOS DE FOCO", "ru" to "ИГРЫ НА ВНИМАНИЕ", "ar" to "ألعاب التركيز",
            "zh" to "专注游戏", "ja" to "集中ゲーム", "ko" to "집중 게임",
            "hi" to "फोकस गेम्स", "nl" to "FOCUS SPELLEN", "pl" to "GRY SKUPIENIA"
        ),

        "addBtn" to mapOf(
            "tr" to "EKLE", "en" to "ADD", "es" to "AÑADIR",
            "de" to "HINZUFÜGEN", "fr" to "AJOUTER", "it" to "AGGIUNGI",
            "pt" to "ADICIONAR", "ru" to "ДОБАВИТЬ", "ar" to "إضافة",
            "zh" to "添加", "ja" to "追加", "ko" to "추가",
            "hi" to "जोड़ें", "nl" to "TOEVOEGEN", "pl" to "DODAJ"
        ),

        "addSmall" to mapOf(
            "tr" to "Ekle", "en" to "Add", "es" to "Añadir",
            "de" to "Hinzufügen", "fr" to "Ajouter", "it" to "Aggiungi",
            "pt" to "Adicionar", "ru" to "Добавить", "ar" to "إضافة",
            "zh" to "添加", "ja" to "追加", "ko" to "추가",
            "hi" to "जोड़ें", "nl" to "Toevoegen", "pl" to "Dodaj"
        ),

        "general" to mapOf(
            "tr" to "Genel", "en" to "General", "es" to "General",
            "de" to "Allgemein", "fr" to "Général", "it" to "Generale",
            "pt" to "Geral", "ru" to "Общее", "ar" to "عام",
            "zh" to "常规", "ja" to "一般", "ko" to "일반",
            "hi" to "सामान्य", "nl" to "Algemeen", "pl" to "Ogólne"
        ),

        "goBack" to mapOf(
            "tr" to "Geri Dön", "en" to "Go Back", "es" to "Volver",
            "de" to "Zurück", "fr" to "Retour", "it" to "Indietro",
            "pt" to "Voltar", "ru" to "Назад", "ar" to "رجوع",
            "zh" to "返回", "ja" to "戻る", "ko" to "뒤로",
            "hi" to "वापस जाएं", "nl" to "Terug", "pl" to "Wstecz"
        ),

        "dailyChallenge" to mapOf(
            "tr" to "GÜNLÜK MEYDAN OKUMA", "en" to "DAILY CHALLENGE", "es" to "RETO DIARIO",
            "de" to "TÄGLICHE HERAUSFORDERUNG", "fr" to "DÉFI QUOTIDIEN", "it" to "SFIDA GIORNALIERA",
            "pt" to "DESAFIO DIÁRIO", "ru" to "ЕЖЕДНЕВНОЕ ИСПЫТАНИЕ", "ar" to "تحدي يومي",
            "zh" to "每日挑战", "ja" to "デイリーチャレンジ", "ko" to "일일 도전",
            "hi" to "दैनिक चुनौती", "nl" to "DAGELIJKSE UITDAGING", "pl" to "CODZIENNE WYZWANIE"
        ),

        "dailyMotivation" to mapOf(
            "tr" to "GÜNLÜK MOTİVASYON", "en" to "DAILY MOTIVATION", "es" to "MOTIVACIÓN DIARIA",
            "de" to "TÄGLICHE MOTIVATION", "fr" to "MOTIVATION QUOTIDIENNE", "it" to "MOTIVAZIONE GIORNALIERA",
            "pt" to "MOTIVAÇÃO DIÁRIA", "ru" to "ЕЖЕДНЕВНАЯ МОТИВАЦИЯ", "ar" to "تحفيز يومي",
            "zh" to "每日动力", "ja" to "デイリーモチベーション", "ko" to "일일 동기부여",
            "hi" to "दैनिक प्रेरणा", "nl" to "DAGELIJKSE MOTIVATIE", "pl" to "CODZIENNA MOTYWACJA"
        ),

        "todayGoal" to mapOf(
            "tr" to "GÜNÜN ODAĞI: ", "en" to "TODAY'S GOAL: ", "es" to "OBJETIVO DE HOY: ",
            "de" to "HEUTIGES ZIEL: ", "fr" to "OBJECTIF DU JOUR : ", "it" to "OBIETTIVO DI OGGI: ",
            "pt" to "OBJETIVO DE HOJE: ", "ru" to "ЦЕЛЬ НА СЕГОДНЯ: ", "ar" to "هدف اليوم: ",
            "zh" to "今日目标：", "ja" to "今日の目標: ", "ko" to "오늘의 목표: ",
            "hi" to "आज का लक्ष्य: ", "nl" to "DOEL VAN VANDAAG: ", "pl" to "CEL DNIA: "
        ),

        "taskTitle" to mapOf(
            "tr" to "Görev Başlığı", "en" to "Task Title", "es" to "Título de tarea",
            "de" to "Aufgabentitel", "fr" to "Titre de tâche", "it" to "Titolo attività",
            "pt" to "Título da tarefa", "ru" to "Заголовок задачи", "ar" to "عنوان المهمة",
            "zh" to "任务标题", "ja" to "タスクタイトル", "ko" to "작업 제목",
            "hi" to "कार्य शीर्षक", "nl" to "Taaktitel", "pl" to "Tytuł zadania"
        ),

        "taskSingular" to mapOf(
            "tr" to "Görev", "en" to "Task", "es" to "Tarea",
            "de" to "Aufgabe", "fr" to "Tâche", "it" to "Attività",
            "pt" to "Tarefa", "ru" to "Задача", "ar" to "مهمة",
            "zh" to "任务", "ja" to "タスク", "ko" to "작업",
            "hi" to "कार्य", "nl" to "Taak", "pl" to "Zadanie"
        ),

        "editTask" to mapOf(
            "tr" to "Görevi Düzenle", "en" to "Edit Task", "es" to "Editar tarea",
            "de" to "Aufgabe bearbeiten", "fr" to "Modifier la tâche", "it" to "Modifica attività",
            "pt" to "Editar tarefa", "ru" to "Изменить задачу", "ar" to "تحرير المهمة",
            "zh" to "编辑任务", "ja" to "タスク編集", "ko" to "작업 편집",
            "hi" to "कार्य संपादित करें", "nl" to "Taak bewerken", "pl" to "Edytuj zadanie"
        ),

        "deleteTaskQ" to mapOf(
            "tr" to "Görevi Sil?", "en" to "Delete Task?", "es" to "¿Eliminar tarea?",
            "de" to "Aufgabe löschen?", "fr" to "Supprimer la tâche ?", "it" to "Eliminare attività?",
            "pt" to "Excluir tarefa?", "ru" to "Удалить задачу?", "ar" to "حذف المهمة؟",
            "zh" to "删除任务？", "ja" to "タスクを削除？", "ko" to "작업 삭제?",
            "hi" to "कार्य हटाएं?", "nl" to "Taak verwijderen?", "pl" to "Usunąć zadanie?"
        ),

        "remindersUpcoming" to mapOf(
            "tr" to "HATIRLATMALAR VE SIRADAKİLER", "en" to "REMINDERS & UPCOMING", "es" to "RECORDATORIOS Y PRÓXIMOS",
            "de" to "ERINNERUNGEN & ANSTEHENDE", "fr" to "RAPPELS & À VENIR", "it" to "PROMEMORIA E PROSSIMI",
            "pt" to "LEMBRETES E PRÓXIMOS", "ru" to "НАПОМИНАНИЯ И ПРЕДСТОЯЩИЕ", "ar" to "التذكيرات والقادمة",
            "zh" to "提醒和即将到来", "ja" to "リマインダーと予定", "ko" to "알림 및 예정",
            "hi" to "रिमाइंडर और आगामी", "nl" to "HERINNERINGEN & AANKOMEND", "pl" to "PRZYPOMNIENIA I NADCHODZĄCE"
        ),

        "quickReaction" to mapOf(
            "tr" to "HIZLI REAKSİYON", "en" to "QUICK REACTION", "es" to "REACCIÓN RÁPIDA",
            "de" to "SCHNELLE REAKTION", "fr" to "RAPIDITÉ", "it" to "REAZIONE RAPIDA",
            "pt" to "REAÇÃO RÁPIDA", "ru" to "БЫСТРАЯ РЕАКЦИЯ", "ar" to "رد فعل سريع",
            "zh" to "快速反应", "ja" to "クイックリアクション", "ko" to "빠른 반응",
            "hi" to "त्वरित प्रतिक्रिया", "nl" to "SNELLE REACTIE", "pl" to "SZYBKA REAKCJA"
        ),

        "selectReminderTime" to mapOf(
            "tr" to "Hatırlatma Saatini Seç", "en" to "Select Reminder Time", "es" to "Seleccionar hora de recordatorio",
            "de" to "Erinnerungszeit wählen", "fr" to "Sélectionner l'heure de rappel", "it" to "Seleziona ora promemoria",
            "pt" to "Selecionar hora do lembrete", "ru" to "Выбрать время напоминания", "ar" to "اختر وقت التذكير",
            "zh" to "选择提醒时间", "ja" to "リマインダー時間を選択", "ko" to "알림 시간 선택",
            "hi" to "रिमाइंडर समय चुनें", "nl" to "Herinneringstijd kiezen", "pl" to "Wybierz czas przypomnienia"
        ),

        "reminderSettings" to mapOf(
            "tr" to "Hatırlatıcı Ayarları", "en" to "Reminder Settings", "es" to "Ajustes de recordatorio",
            "de" to "Erinnerungseinstellungen", "fr" to "Paramètres de rappel", "it" to "Impostazioni promemoria",
            "pt" to "Configurações de lembrete", "ru" to "Настройки напоминания", "ar" to "إعدادات التذكير",
            "zh" to "提醒设置", "ja" to "リマインダー設定", "ko" to "알림 설정",
            "hi" to "रिमाइंडर सेटिंग्स", "nl" to "Herinneringsinstellingen", "pl" to "Ustawienia przypomnień"
        ),

        "setReminder" to mapOf(
            "tr" to "Hatırlatıcı Kur", "en" to "Set Reminder", "es" to "Configurar recordatorio",
            "de" to "Erinnerung festlegen", "fr" to "Définir un rappel", "it" to "Imposta promemoria",
            "pt" to "Definir lembrete", "ru" to "Установить напоминание", "ar" to "تعيين تذكير",
            "zh" to "设置提醒", "ja" to "リマインダーを設定", "ko" to "알림 설정",
            "hi" to "रिमाइंडर सेट करें", "nl" to "Herinnering instellen", "pl" to "Ustaw przypomnienie"
        ),

        "reminderSetOk" to mapOf(
            "tr" to "Hatırlatıcı kuruldu.", "en" to "Reminder set.", "es" to "Recordatorio configurado.",
            "de" to "Erinnerung festgelegt.", "fr" to "Rappel défini.", "it" to "Promemoria impostato.",
            "pt" to "Lembrete definido.", "ru" to "Напоминание установлено.", "ar" to "تم تعيين التذكير.",
            "zh" to "提醒已设置。", "ja" to "リマインダーを設定しました。", "ko" to "알림이 설정되었습니다.",
            "hi" to "रिमाइंडर सेट हो गया।", "nl" to "Herinnering ingesteld.", "pl" to "Przypomnienie ustawione."
        ),

        "noData" to mapOf(
            "tr" to "Henüz oyuncu yok.", "en" to "No data found.", "es" to "Sin datos.",
            "de" to "Keine Daten.", "fr" to "Aucune donnée.", "it" to "Nessun dato.",
            "pt" to "Sem dados.", "ru" to "Нет данных.", "ar" to "لا توجد بيانات.",
            "zh" to "暂无数据。", "ja" to "データなし。", "ko" to "데이터 없음.",
            "hi" to "कोई डेटा नहीं।", "nl" to "Geen gegevens.", "pl" to "Brak danych."
        ),

        "noTeams" to mapOf(
            "tr" to "Henüz takım bulunamadı.", "en" to "No teams found.", "es" to "No se encontraron equipos.",
            "de" to "Keine Teams gefunden.", "fr" to "Aucune équipe trouvée.", "it" to "Nessuna squadra trovata.",
            "pt" to "Nenhuma equipe encontrada.", "ru" to "Команды не найдены.", "ar" to "لا توجد فرق.",
            "zh" to "未找到团队。", "ja" to "チームなし。", "ko" to "팀 없음.",
            "hi" to "कोई टीम नहीं मिली।", "nl" to "Geen teams gevonden.", "pl" to "Nie znaleziono zespołów."
        ),

        "easy" to mapOf(
            "tr" to "KOLAY", "en" to "EASY", "es" to "FÁCIL",
            "de" to "EINFACH", "fr" to "FACILE", "it" to "FACILE",
            "pt" to "FÁCIL", "ru" to "ЛЕГКО", "ar" to "سهل",
            "zh" to "简单", "ja" to "かんたん", "ko" to "쉬움",
            "hi" to "आसान", "nl" to "MAKELIJK", "pl" to "ŁATWE"
        ),

        "close" to mapOf(
            "tr" to "Kapat", "en" to "Close", "es" to "Cerrar",
            "de" to "Schließen", "fr" to "Fermer", "it" to "Chiudi",
            "pt" to "Fechar", "ru" to "Закрыть", "ar" to "إغلاق",
            "zh" to "关闭", "ja" to "閉じる", "ko" to "닫기",
            "hi" to "बंद करें", "nl" to "Sluiten", "pl" to "Zamknij"
        ),

        "save" to mapOf(
            "tr" to "Kaydet", "en" to "Save", "es" to "Guardar",
            "de" to "Speichern", "fr" to "Enregistrer", "it" to "Salva",
            "pt" to "Salvar", "ru" to "Сохранить", "ar" to "حفظ",
            "zh" to "保存", "ja" to "保存", "ko" to "저장",
            "hi" to "सहेजें", "nl" to "Opslaan", "pl" to "Zapisz"
        ),

        "code" to mapOf(
            "tr" to "Kod", "en" to "Code", "es" to "Código",
            "de" to "Code", "fr" to "Code", "it" to "Codice",
            "pt" to "Código", "ru" to "Код", "ar" to "رمز",
            "zh" to "代码", "ja" to "コード", "ko" to "코드",
            "hi" to "कोड", "nl" to "Code", "pl" to "Kod"
        ),

        "leaderboardFull" to mapOf(
            "tr" to "LİDERLİK TABLOSU", "en" to "LEADERBOARD", "es" to "TABLA DE POSICIONES",
            "de" to "BESTENLISTE", "fr" to "CLASSEMENT", "it" to "CLASSIFICA",
            "pt" to "RANKING", "ru" to "РЕЙТИНГ", "ar" to "المتصدرون",
            "zh" to "排行榜", "ja" to "ランキング", "ko" to "리더보드",
            "hi" to "लीडरबोर्ड", "nl" to "LEIDERBORD", "pl" to "RANKING"
        ),

        "message" to mapOf(
            "tr" to "MESAJ", "en" to "MESSAGE", "es" to "MENSAJE",
            "de" to "NACHRICHT", "fr" to "MESSAGE", "it" to "MESSAGGIO",
            "pt" to "MENSAGEM", "ru" to "СООБЩЕНИЕ", "ar" to "رسالة",
            "zh" to "消息", "ja" to "メッセージ", "ko" to "메시지",
            "hi" to "संदेश", "nl" to "BERICHT", "pl" to "WIADOMOŚĆ"
        ),

        "insufficient" to mapOf(
            "tr" to "Maalesef, yetersizsin. ✍️", "en" to "Unfortunately, insufficient. ✍️", "es" to "Lamentablemente, insuficiente. ✍️",
            "de" to "Leider unzureichend. ✍️", "fr" to "Malheureusement, insuffisant. ✍️", "it" to "Sfortunatamente, insufficiente. ✍️",
            "pt" to "Infelizmente, insuficiente. ✍️", "ru" to "К сожалению, недостаточно. ✍️", "ar" to "للأسف، غير كافٍ. ✍️",
            "zh" to "很遗憾，不够。✍️", "ja" to "残念、不十分です。✍️", "ko" to "아쉽게도 부족합니다. ✍️",
            "hi" to "दुर्भाग्यवश, अपर्याप्त। ✍️", "nl" to "Helaas, onvoldoende. ✍️", "pl" to "Niestety, niewystarczająco. ✍️"
        ),

        "needBreak" to mapOf(
            "tr" to "Molaya mı ihtiyacın var? Sağlıklı bir aktivite seç.", "en" to "Need a break? Choose a healthy activity.", "es" to "¿Necesitas un descanso? Elige una actividad saludable.",
            "de" to "Pause nötig? Wähle eine gesunde Aktivität.", "fr" to "Besoin d'une pause ? Choisissez une activité saine.", "it" to "Hai bisogno di una pausa? Scegli un'attività sana.",
            "pt" to "Precisa de uma pausa? Escolha uma atividade saudável.", "ru" to "Нужен перерыв? Выберите здоровое занятие.", "ar" to "تحتاج استراحة؟ اختر نشاطاً صحياً.",
            "zh" to "需要休息？选择一项健康活动。", "ja" to "休憩が必要？健康的な活動を選ぼう。", "ko" to "휴식 필요? 건강한 활동을 선택하세요.",
            "hi" to "ब्रेक चाहिए? एक स्वस्थ गतिविधि चुनें।", "nl" to "Pauze nodig? Kies een gezonde activiteit.", "pl" to "Potrzebujesz przerwy? Wybierz zdrową aktywność."
        ),

        "whatFocus" to mapOf(
            "tr" to "Neye odaklanacaksın?", "en" to "What will you focus on?", "es" to "¿En qué te enfocarás?",
            "de" to "Worauf wirst du dich fokussieren?", "fr" to "Sur quoi vas-tu te concentrer ?", "it" to "Su cosa ti concentrerai?",
            "pt" to "No que você vai focar?", "ru" to "На чём сосредоточишься?", "ar" to "على ماذا ستركز؟",
            "zh" to "你要专注于什么？", "ja" to "何に集中しますか？", "ko" to "무엇에 집중할 건가요?",
            "hi" to "आप किस पर ध्यान केंद्रित करेंगे?", "nl" to "Waarop focus je?", "pl" to "Na czym się skupisz?"
        ),

        "details" to mapOf(
            "tr" to "Notlar", "en" to "Details", "es" to "Detalles",
            "de" to "Details", "fr" to "Détails", "it" to "Dettagli",
            "pt" to "Detalhes", "ru" to "Детали", "ar" to "تفاصيل",
            "zh" to "详情", "ja" to "詳細", "ko" to "세부사항",
            "hi" to "विवरण", "nl" to "Details", "pl" to "Szczegóły"
        ),

        "notes" to mapOf(
            "tr" to "Notlar", "en" to "Notes", "es" to "Notas",
            "de" to "Notizen", "fr" to "Notes", "it" to "Note",
            "pt" to "Notas", "ru" to "Заметки", "ar" to "ملاحظات",
            "zh" to "备注", "ja" to "ノート", "ko" to "메모",
            "hi" to "टिप्पणियाँ", "nl" to "Notities", "pl" to "Notatki"
        ),

        "focusSessionsToday" to mapOf(
            "tr" to "ODAKLANMA SEANSLARI (BUGÜN)", "en" to "FOCUS SESSIONS (TODAY)", "es" to "SESIONES DE ENFOQUE (HOY)",
            "de" to "FOKUS-SITZUNGEN (HEUTE)", "fr" to "SESSIONS DE CONCENTRATION (AUJOURD'HUI)", "it" to "SESSIONI DI CONCENTRAZIONE (OGGI)",
            "pt" to "SESSÕES DE FOCO (HOJE)", "ru" to "СЕССИИ КОНЦЕНТРАЦИИ (СЕГОДНЯ)", "ar" to "جلسات التركيز (اليوم)",
            "zh" to "专注会话（今天）", "ja" to "集中セッション（今日）", "ko" to "집중 세션 (오늘)",
            "hi" to "फोकस सत्र (आज)", "nl" to "FOCUSS SESSIES (VANDAAG)", "pl" to "SESJE SKUPIENIA (DZIŚ)"
        ),

        "officeUpgrades" to mapOf(
            "tr" to "OFİS YÜKSELTMELERİ", "en" to "OFFICE UPGRADES", "es" to "MEJORAS DE OFICINA",
            "de" to "BÜRO-UPGRADES", "fr" to "AMÉLIORATIONS DU BUREAU", "it" to "AGGIORNAMENTI UFFICIO",
            "pt" to "MELHORIAS DO ESCRITÓRIO", "ru" to "УЛУЧШЕНИЯ ОФИСА", "ar" to "ترقيات المكتب",
            "zh" to "办公室升级", "ja" to "オフィスアップグレード", "ko" to "오피스 업그레이드",
            "hi" to "कार्यालय अपग्रेड", "nl" to "KANTOOR UPGRADES", "pl" to "ULEPSZENIA BIURA"
        ),

        "medium" to mapOf(
            "tr" to "ORTA", "en" to "MEDIUM", "es" to "MEDIO",
            "de" to "MITTEL", "fr" to "MOYEN", "it" to "MEDIO",
            "pt" to "MÉDIO", "ru" to "СРЕДНЕ", "ar" to "متوسط",
            "zh" to "中等", "ja" to "ふつう", "ko" to "보통",
            "hi" to "मध्यम", "nl" to "GEMIDDELD", "pl" to "ŚREDNI"
        ),

        "players" to mapOf(
            "tr" to "OYUNCULAR", "en" to "PLAYERS", "es" to "JUGADORES",
            "de" to "SPIELER", "fr" to "JOUEURS", "it" to "GIOCATORI",
            "pt" to "JOGADORES", "ru" to "ИГРОКИ", "ar" to "لاعبون",
            "zh" to "玩家", "ja" to "プレイヤー", "ko" to "플레이어",
            "hi" to "खिलाड़ी", "nl" to "SPELERS", "pl" to "GRACZE"
        ),

        "loadingPlayers" to mapOf(
            "tr" to "Oyuncular yükleniyor...", "en" to "Loading players...", "es" to "Cargando jugadores...",
            "de" to "Spieler werden geladen...", "fr" to "Chargement des joueurs...", "it" to "Caricamento giocatori...",
            "pt" to "Carregando jogadores...", "ru" to "Загрузка игроков...", "ar" to "تحميل اللاعبين...",
            "zh" to "加载玩家中...", "ja" to "プレイヤーを読み込み中...", "ko" to "플레이어 로딩 중...",
            "hi" to "खिलाड़ी लोड हो रहे हैं...", "nl" to "Spelers laden...", "pl" to "Ładowanie graczy..."
        ),

        "waterReminderShort" to mapOf(
            "tr" to "SU HATIRLATICI", "en" to "WATER REMINDER", "es" to "RECORDATORIO DE AGUA",
            "de" to "WASSER-ERINNERUNG", "fr" to "RAPPEL D'EAU", "it" to "PROMEMORIA ACQUA",
            "pt" to "LEMBRETE DE ÁGUA", "ru" to "НАПОМИНАНИЕ О ВОДЕ", "ar" to "تذكير الماء",
            "zh" to "饮水提醒", "ja" to "水分リマインダー", "ko" to "물 알림",
            "hi" to "पानी रिमाइंडर", "nl" to "WATERHERINNERING", "pl" to "PRZYPOMNIENIE WODY"
        ),

        "iDrankWater" to mapOf(
            "tr" to "SU İÇTİM", "en" to "I DRANK WATER", "es" to "BEBÍ AGUA",
            "de" to "ICH HABE WASSER GETRUNKEN", "fr" to "J'AI BU DE L'EAU", "it" to "HO BEVUTO ACQUA",
            "pt" to "BEBI ÁGUA", "ru" to "Я ВЫПИЛ ВОДУ", "ar" to "شربت الماء",
            "zh" to "我喝了水", "ja" to "水を飲んだ", "ko" to "물을 마셨다",
            "hi" to "मैंने पानी पिया", "nl" to "IK HEB WATER GEDRONKEN", "pl" to "WYPIŁEM WODĘ"
        ),

        "streak" to mapOf(
            "tr" to "Seri", "en" to "Streak", "es" to "Racha",
            "de" to "Serie", "fr" to "Série", "it" to "Serie",
            "pt" to "Sequência", "ru" to "Серия", "ar" to "سلسلة",
            "zh" to "连续", "ja" to "連続", "ko" to "연속",
            "hi" to "श्रृंखला", "nl" to "Reeks", "pl" to "Seria"
        ),

        "deleteBtn" to mapOf(
            "tr" to "Sil", "en" to "Delete", "es" to "Eliminar",
            "de" to "Löschen", "fr" to "Supprimer", "it" to "Elimina",
            "pt" to "Excluir", "ru" to "Удалить", "ar" to "حذف",
            "zh" to "删除", "ja" to "削除", "ko" to "삭제",
            "hi" to "हटाएं", "nl" to "Verwijderen", "pl" to "Usuń"
        ),

        "chimeInterval" to mapOf(
            "tr" to "Sinyal Aralığı: ", "en" to "Chime Interval: ", "es" to "Intervalo de campana: ",
            "de" to "Glockenintervall: ", "fr" to "Intervalle de carillon : ", "it" to "Intervallo campanello: ",
            "pt" to "Intervalo de sinal: ", "ru" to "Интервал сигнала: ", "ar" to "فاصل النغمة: ",
            "zh" to "提示音间隔：", "ja" to "チャイム間隔: ", "ko" to "차임 간격: ",
            "hi" to "छाइम अंतराल: ", "nl" to "Belinterval: ", "pl" to "Interwał dzwonka: "
        ),

        "remindDrinkWater" to mapOf(
            "tr" to "Su içmemi hatırlat", "en" to "Remind me to drink water", "es" to "Recuérdame beber agua",
            "de" to "Erinnere mich, Wasser zu trinken", "fr" to "Rappelez-moi de boire de l'eau", "it" to "Ricordami di bere acqua",
            "pt" to "Lembre-me de beber água", "ru" to "Напоминай пить воду", "ar" to "ذكرني بشرب الماء",
            "zh" to "提醒我喝水", "ja" to "水を飲むようリマインド", "ko" to "물 마시기 알림",
            "hi" to "मुझे पानी पीने के लिए याद दिलाएं", "nl" to "Herinner me om water te drinken", "pl" to "Przypominaj mi o piciu wody"
        ),

        "minsLabel" to mapOf(
            "tr" to "Süre", "en" to "Mins", "es" to "Min",
            "de" to "Min", "fr" to "Min", "it" to "Min",
            "pt" to "Min", "ru" to "Мин", "ar" to "دقيقة",
            "zh" to "分钟", "ja" to "分", "ko" to "분",
            "hi" to "मिनट", "nl" to "Min", "pl" to "Min"
        ),

        "teams" to mapOf(
            "tr" to "TAKIMLAR", "en" to "TEAMS", "es" to "EQUIPOS",
            "de" to "TEAMS", "fr" to "ÉQUIPES", "it" to "SQUADRE",
            "pt" to "EQUIPES", "ru" to "КОМАНДЫ", "ar" to "الفرق",
            "zh" to "团队", "ja" to "チーム", "ko" to "팀",
            "hi" to "टीमें", "nl" to "TEAMS", "pl" to "DRUŻYNY"
        ),

        "completedUpper" to mapOf(
            "tr" to "TAMAMLANAN", "en" to "COMPLETED", "es" to "COMPLETADO",
            "de" to "ABGESCHLOSSEN", "fr" to "TERMINÉ", "it" to "COMPLETATO",
            "pt" to "CONCLUÍDO", "ru" to "ЗАВЕРШЁННЫЕ", "ar" to "مكتمل",
            "zh" to "已完成", "ja" to "完了", "ko" to "완료",
            "hi" to "पूर्ण", "nl" to "VOLTOOID", "pl" to "UKOŃCZONE"
        ),

        "congrats" to mapOf(
            "tr" to "TEBRİKLER!", "en" to "CONGRATULATIONS!", "es" to "¡FELICIDADES!",
            "de" to "GLÜCKWUNSCH!", "fr" to "FÉLICITATIONS !", "it" to "CONGRATULAZIONI!",
            "pt" to "PARABÉNS!", "ru" to "ПОЗДРАВЛЯЕМ!", "ar" to "تهانينا!",
            "zh" to "恭喜！", "ja" to "おめでとう！", "ko" to "축하합니다!",
            "hi" to "बधाई हो!", "nl" to "GEFELICITEERD!", "pl" to "GRATULACJE!"
        ),

        "recover" to mapOf(
            "tr" to "TELAFİ ET", "en" to "RECOVER", "es" to "RECUPERAR",
            "de" to "WIEDERHERSTELLEN", "fr" to "RÉCUPÉRER", "it" to "RECUPERA",
            "pt" to "RECUPERAR", "ru" to "ВОССТАНОВИТЬ", "ar" to "استعادة",
            "zh" to "恢复", "ja" to "回復", "ko" to "복구",
            "hi" to "पुनर्प्राप्त करें", "nl" to "HERSTELLEN", "pl" to "ODZYSKAJ"
        ),

        "estDuration" to mapOf(
            "tr" to "Tahmini Süre (Dk)", "en" to "Estimated Duration (mins)", "es" to "Duración estimada (min)",
            "de" to "Geschätzte Dauer (Min)", "fr" to "Durée estimée (min)", "it" to "Durata stimata (min)",
            "pt" to "Duração estimada (min)", "ru" to "Оценка длительности (мин)", "ar" to "المدة المقدرة (دقيقة)",
            "zh" to "预计时长（分钟）", "ja" to "予想時間（分）", "ko" to "예상 시간 (분)",
            "hi" to "अनुमानित समय (मिनट)", "nl" to "Geschatte duur (min)", "pl" to "Szacowany czas (min)"
        ),

        "terminalColor" to mapOf(
            "tr" to "Terminal Renk Şeması (Premium)", "en" to "Terminal Color Scheme (Premium)", "es" to "Esquema de color (Premium)",
            "de" to "Terminal-Farbschema (Premium)", "fr" to "Schéma de couleurs (Premium)", "it" to "Schema colori (Premium)",
            "pt" to "Esquema de cores (Premium)", "ru" to "Цветовая схема (Premium)", "ar" to "نظام الألوان (Premium)",
            "zh" to "终端配色方案 (Premium)", "ja" to "ターミナル配色 (Premium)", "ko" to "터미널 색상 (Premium)",
            "hi" to "टर्मिनल रंग योजना (Premium)", "nl" to "Terminal kleurenschema (Premium)", "pl" to "Schemat kolorów (Premium)"
        ),

        "interrupted" to mapOf(
            "tr" to "YARIM KALAN", "en" to "INTERRUPTED", "es" to "INTERRUMPIDO",
            "de" to "UNTERBROCHEN", "fr" to "INTERROMPU", "it" to "INTERROTTO",
            "pt" to "INTERROMPIDO", "ru" to "ПРЕРВАННЫЕ", "ar" to "مقاطع",
            "zh" to "已中断", "ja" to "中断", "ko" to "중단됨",
            "hi" to "बाधित", "nl" to "ONDERBROKEN", "pl" to "PRZERWANE"
        ),

        "noUpcoming" to mapOf(
            "tr" to "Yaklaşan hatırlatıcı yok.", "en" to "No upcoming reminders.", "es" to "No hay recordatorios próximos.",
            "de" to "Keine anstehenden Erinnerungen.", "fr" to "Aucun rappel à venir.", "it" to "Nessun promemoria prossimo.",
            "pt" to "Nenhum lembrete próximo.", "ru" to "Нет предстоящих напоминаний.", "ar" to "لا توجد تذكيرات قادمة.",
            "zh" to "没有即将到来的提醒。", "ja" to "今後のリマインダーなし。", "ko" to "예정된 알림 없음.",
            "hi" to "कोई आगामी रिमाइंडर नहीं।", "nl" to "Geen aankomende herinneringen.", "pl" to "Brak nadchodzących przypomnień."
        ),

        "haveInterrupted" to mapOf(
            "tr" to "Yarım kalan seansların var.", "en" to "You have interrupted sessions.", "es" to "Tienes sesiones interrumpidas.",
            "de" to "Du hast unterbrochene Sitzungen.", "fr" to "Vous avez des sessions interrompues.", "it" to "Hai sessioni interrotte.",
            "pt" to "Você tem sessões interrompidas.", "ru" to "У вас есть прерванные сессии.", "ar" to "لديك جلسات مقاطعة.",
            "zh" to "您有中断的会话。", "ja" to "中断されたセッションがあります。", "ko" to "중단된 세션이 있습니다.",
            "hi" to "आपके पास बाधित सत्र हैं।", "nl" to "Je hebt onderbroken sessies.", "pl" to "Masz przerwane sesje."
        ),

        "upgradeBtn" to mapOf(
            "tr" to "YÜKSELT", "en" to "UPGRADE", "es" to "MEJORAR",
            "de" to "UPGRADEN", "fr" to "AMÉLIORER", "it" to "AGGIORNA",
            "pt" to "ATUALIZAR", "ru" to "УЛУЧШИТЬ", "ar" to "ترقية",
            "zh" to "升级", "ja" to "アップグレード", "ko" to "업그레이드",
            "hi" to "अपग्रेड करें", "nl" to "UPGRADEN", "pl" to "ULEPSZ"
        ),

        "hard" to mapOf(
            "tr" to "ZOR", "en" to "HARD", "es" to "DIFÍCIL",
            "de" to "SCHWER", "fr" to "DIFFICILE", "it" to "DIFFICILE",
            "pt" to "DIFÍCIL", "ru" to "СЛОЖНО", "ar" to "صعب",
            "zh" to "困难", "ja" to "むずかしい", "ko" to "어려움",
            "hi" to "कठिन", "nl" to "MOEILIJK", "pl" to "TRUDNE"
        ),

        "intervalChimes" to mapOf(
            "tr" to "Zaman Farkındalığı Sinyalleri", "en" to "Interval Chimes", "es" to "Campanas de intervalo",
            "de" to "Intervall-Glocken", "fr" to "Carillons d'intervalle", "it" to "Campanelli di intervallo",
            "pt" to "Sinais de intervalo", "ru" to "Интервальные сигналы", "ar" to "نغمات الفواصل",
            "zh" to "间隔提示音", "ja" to "インターバルチャイム", "ko" to "간격 차임",
            "hi" to "अंतराल घंटी", "nl" to "Intervalsignalen", "pl" to "Dzwonki interwałowe"
        ),

        "dontBreakChain" to mapOf(
            "tr" to "Zinciri kırma! İlk alışkanlığını ekle.", "en" to "Don't break the chain! Add your first habit.", "es" to "¡No rompas la cadena! Añade tu primer hábito.",
            "de" to "Brich die Kette nicht! Füge deine erste Gewohnheit hinzu.", "fr" to "Ne casse pas la chaîne ! Ajoute ta première habitude.", "it" to "Non rompere la catena! Aggiungi la tua prima abitudine.",
            "pt" to "Não quebre a corrente! Adicione seu primeiro hábito.", "ru" to "Не разрывай цепь! Добавь первую привычку.", "ar" to "لا تكسر السلسلة! أضف عادتك الأولى.",
            "zh" to "不要断链！添加你的第一个习惯。", "ja" to "チェーンを切るな！最初の習慣を追加。", "ko" to "체인을 끊지 마세요! 첫 습관을 추가하세요.",
            "hi" to "श्रृंखला मत तोड़ो! अपनी पहली आदत जोड़ें।", "nl" to "Breek de ketting niet! Voeg je eerste gewoonte toe.", "pl" to "Nie przerywaj łańcucha! Dodaj swój pierwszy nawyk."
        ),

        "minShort" to mapOf(
            "tr" to "dk", "en" to "min", "es" to "min",
            "de" to "Min", "fr" to "min", "it" to "min",
            "pt" to "min", "ru" to "мин", "ar" to "د",
            "zh" to "分", "ja" to "分", "ko" to "분",
            "hi" to "मि", "nl" to "min", "pl" to "min"
        ),

        "offlineSession" to mapOf(
            "tr" to "ÇEVRİMDIŞI OTURUM", "en" to "OFFLINE SESSION", "es" to "SESIÓN SIN CONEXIÓN",
            "de" to "OFFLINE-SITZUNG", "fr" to "SESSION HORS LIGNE", "it" to "SESSIONE OFFLINE",
            "pt" to "SESSÃO OFFLINE", "ru" to "ОФЛАЙН-СЕССИЯ", "ar" to "جلسة دون اتصال",
            "zh" to "离线会话", "ja" to "オフラインセッション", "ko" to "오프라인 세션",
            "hi" to "ऑफलाइन सत्र", "nl" to "OFFLINE SESSIE", "pl" to "SESJA OFFLINE"
        ),

        "playing" to mapOf(
            "tr" to "Çalıyor", "en" to "Playing", "es" to "Reproduciendo",
            "de" to "Spielt", "fr" to "Lecture", "it" to "Riproduzione",
            "pt" to "Reproduzindo", "ru" to "Воспроизведение", "ar" to "يشغل",
            "zh" to "播放中", "ja" to "再生中", "ko" to "재생 중",
            "hi" to "चल रहा है", "nl" to "Afspelen", "pl" to "Odtwarzanie"
        )
    ) }

    private val STRINGS_PART2: Map<String, Map<String, String>> by lazy { mapOf(

        "greatJob" to mapOf(
            "tr" to "Çok başarılısın! 🏆", "en" to "Great job! 🏆", "es" to "¡Excelente! 🏆",
            "de" to "Großartig! 🏆", "fr" to "Excellent ! 🏆", "it" to "Ottimo! 🏆",
            "pt" to "Mandou bem! 🏆", "ru" to "Отлично! 🏆", "ar" to "أحسنت! 🏆",
            "zh" to "太棒了！🏆", "ja" to "素晴らしい！🏆", "ko" to "잘했어! 🏆",
            "hi" to "बहुत बढ़िया! 🏆", "nl" to "Goed gedaan! 🏆", "pl" to "Świetnie! 🏆"
        ),

        "rewardsProgress" to mapOf(
            "tr" to "ÖDÜLLER VE İLERLEME", "en" to "REWARDS & PROGRESS", "es" to "RECOMPENSAS Y PROGRESO",
            "de" to "BELOHNUNGEN & FORTSCHRITT", "fr" to "RÉCOMPENSES ET PROGRÈS", "it" to "RICOMPENSE E PROGRESSO",
            "pt" to "RECOMPENSAS E PROGRESSO", "ru" to "НАГРАДЫ И ПРОГРЕСС", "ar" to "المكافآت والتقدم",
            "zh" to "奖励与进度", "ja" to "報酬と進捗", "ko" to "보상 및 진행",
            "hi" to "पुरस्कार और प्रगति", "nl" to "BELONINGEN & VOORUITGANG", "pl" to "NAGRODY I POSTĘP"
        ),

        "claimRewardExit" to mapOf(
            "tr" to "ÖDÜLÜ AL VE ÇIK", "en" to "CLAIM REWARD & EXIT", "es" to "RECLAMAR Y SALIR",
            "de" to "BELONHUNG EINLÖSEN & VERLASSEN", "fr" to "RÉCLAMER ET SORTIR", "it" to "RITIRA ED ESCI",
            "pt" to "RESGATAR E SAIR", "ru" to "ЗАБРАТЬ И ВЫЙТИ", "ar" to "استلم واخرج",
            "zh" to "领取奖励并退出", "ja" to "報酬を受け取って終了", "ko" to "보상 수령 후 종료",
            "hi" to "पुरस्कार लें और बाहर जाएं", "nl" to "INLOSSEN & VERLATEN", "pl" to "ODEBIERZ I WYJDŹ"
        ),

        "priority" to mapOf(
            "tr" to "Öncelik", "en" to "Priority", "es" to "Prioridad",
            "de" to "Priorität", "fr" to "Priorité", "it" to "Priorità",
            "pt" to "Prioridade", "ru" to "Приоритет", "ar" to "الأولوية",
            "zh" to "优先级", "ja" to "優先度", "ko" to "우선순위",
            "hi" to "प्राथमिकता", "nl" to "Prioriteit", "pl" to "Priorytet"
        ),

        "egReadBook" to mapOf(
            "tr" to "örn. Kitap Oku", "en" to "e.g. Read Book", "es" to "ej. Leer un libro",
            "de" to "z.B. Buch lesen", "fr" to "ex. Lire un livre", "it" to "es. Leggi un libro",
            "pt" to "ex. Ler um livro", "ru" to "напр. Читать книгу", "ar" to "مثال: اقرأ كتاباً",
            "zh" to "例如：读书", "ja" to "例：本を読む", "ko" to "예: 책 읽기",
            "hi" to "उदा. किताब पढ़ें", "nl" to "bijv. Boek lezen", "pl" to "np. Czytaj książkę"
        ),

        "progress" to mapOf(
            "tr" to "İlerleme", "en" to "Progress", "es" to "Progreso",
            "de" to "Fortschritt", "fr" to "Progrès", "it" to "Progresso",
            "pt" to "Progresso", "ru" to "Прогресс", "ar" to "التقدم",
            "zh" to "进度", "ja" to "進捗", "ko" to "진행",
            "hi" to "प्रगति", "nl" to "Voortgang", "pl" to "Postęp"
        ),

        "cancel" to mapOf(
            "tr" to "İptal", "en" to "Cancel", "es" to "Cancelar",
            "de" to "Abbrechen", "fr" to "Annuler", "it" to "Annulla",
            "pt" to "Cancelar", "ru" to "Отмена", "ar" to "إلغاء",
            "zh" to "取消", "ja" to "キャンセル", "ko" to "취소",
            "hi" to "रद्द करें", "nl" to "Annuleren", "pl" to "Anuluj"
        ),

        "work" to mapOf(
            "tr" to "İş", "en" to "Work", "es" to "Trabajo",
            "de" to "Arbeit", "fr" to "Travail", "it" to "Lavoro",
            "pt" to "Trabalho", "ru" to "Работа", "ar" to "عمل",
            "zh" to "工作", "ja" to "仕事", "ko" to "업무",
            "hi" to "काम", "nl" to "Werk", "pl" to "Praca"
        ),

        "school" to mapOf(
            "tr" to "Okul", "en" to "School", "es" to "Escuela",
            "de" to "Schule", "fr" to "École", "it" to "Scuola",
            "pt" to "Escola", "ru" to "Школа", "ar" to "مدرسة",
            "zh" to "学校", "ja" to "学校", "ko" to "학교",
            "hi" to "स्कूल", "nl" to "School", "pl" to "Szkoła"
        ),

        "titleLevel" to mapOf(
            "tr" to "Şirket Unvanı / Seviyesi", "en" to "Title / Level", "es" to "Cargo / Nivel",
            "de" to "Titel / Stufe", "fr" to "Titre / Niveau", "it" to "Titolo / Livello",
            "pt" to "Cargo / Nível", "ru" to "Должность / Уровень", "ar" to "المسمى / المستوى",
            "zh" to "职位/级别", "ja" to "役職 / レベル", "ko" to "직함 / 레벨",
            "hi" to "पद / स्तर", "nl" to "Titel / Niveau", "pl" to "Stanowisko / Poziom"
        ),

        "focusRadio" to mapOf(
            "tr" to "📻 ODAK RADYOSU", "en" to "📻 FOCUS RADIO", "es" to "📻 RADIO DE ENFOQUE",
            "de" to "📻 FOKUS-RADIO", "fr" to "📻 RADIO FOCUS", "it" to "📻 RADIO FOCUS",
            "pt" to "📻 RÁDIO FOCO", "ru" to "📻 РАДИО ФОКУСА", "ar" to "📻 راديو التركيز",
            "zh" to "📻 专注电台", "ja" to "📻 フォーカスラジオ", "ko" to "📻 포커스 라디오",
            "hi" to "📻 फोकस रेडियो", "nl" to "📻 FOCUS RADIO", "pl" to "📻 RADIO SKUPIENIA"
        ),

        "habitChain" to mapOf(
            "tr" to "🔥 ALIŞKANLIK ZİNCİRİ", "en" to "🔥 HABIT CHAIN", "es" to "🔥 CADENA DE HÁBITOS",
            "de" to "🔥 GEWOHNHEITSKETTE", "fr" to "🔥 CHAÎNE D'HABITUDES", "it" to "🔥 CATENA DI ABITUDINI",
            "pt" to "🔥 CORRENTE DE HÁBITOS", "ru" to "🔥 ЦЕПЬ ПРИВЫЧЕК", "ar" to "🔥 سلسلة العادات",
            "zh" to "🔥 习惯链", "ja" to "🔥 習慣チェーン", "ko" to "🔥 습관 체인",
            "hi" to "🔥 आदत श्रृंखला", "nl" to "🔥 GEWOONTEKETEN", "pl" to "🔥 ŁAŃCUCH NAWYKÓW"
        ),

        "doneShort" to mapOf(
            "tr" to "Alındı", "en" to "Done", "es" to "Hecho",
            "de" to "Erledigt", "fr" to "Reçu", "it" to "Fatto",
            "pt" to "Feito", "ru" to "Готово", "ar" to "تم",
            "zh" to "完成", "ja" to "完了", "ko" to "완료",
            "hi" to "पूर्ण", "nl" to "Klaar", "pl" to "Gotowe"
        ),

        "backToWork" to mapOf(
            "tr" to "ÇALIŞMAYA DÖN", "en" to "BACK TO WORK", "es" to "VOLVER AL TRABAJO",
            "de" to "ZURÜCK ZUR ARBEIT", "fr" to "RETOUR AU TRAVAIL", "it" to "TORNA AL LAVORO",
            "pt" to "VOLTAR AO TRABALHO", "ru" to "ВЕРНУТЬСЯ К РАБОТЕ", "ar" to "العودة للعمل",
            "zh" to "回到工作", "ja" to "仕事に戻る", "ko" to "업무로 복귀",
            "hi" to "काम पर लौटें", "nl" to "TERUG NAAR WERK", "pl" to "WRÓĆ DO PRACY"
        ),

        "timeForBreak" to mapOf(
            "tr" to "Mola Vakti!", "en" to "Time for a break!", "es" to "¡Hora de descanso!",
            "de" to "Zeit für eine Pause!", "fr" to "Temps de pause !", "it" to "Ora di una pausa!",
            "pt" to "Hora de uma pausa!", "ru" to "Время перерыва!", "ar" to "ح время для استراحة!",
            "zh" to "休息时间！", "ja" to "休憩の時間！", "ko" to "휴식 시간!",
            "hi" to "ब्रेक का समय!", "nl" to "Tijd voor pauze!", "pl" to "Czas na przerwę!"
        ),

        "enjoyCoffee" to mapOf(
            "tr" to "Kahve molasının tadını çıkar!", "en" to "Enjoy your coffee break.", "es" to "Disfruta tu pausa de café.",
            "de" to "Genieße deine Kaffeepause.", "fr" to "Profitez de votre pause café.", "it" to "Goditi la pausa caffè.",
            "pt" to "Aproveite sua pausa para café.", "ru" to "Наслаждайтесь кофейной паузой.", "ar" to "استمتع براحة القهوة.",
            "zh" to "享受你的咖啡休息。", "ja" to "コーヒーブレイクを楽しんで。", "ko" to "커피 브레이크를 즐기세요.",
            "hi" to "अपने कॉफी ब्रेक का आनंद लें।", "nl" to "Geniet van je koffiepauze.", "pl" to "Ciesz się przerwą na kawę."
        ),

        "workedHard" to mapOf(
            "tr" to "Bugün çok iyi çalıştın.", "en" to "You've worked hard.", "es" to "Has trabajado duro.",
            "de" to "Du hast hart gearbeitet.", "fr" to "Vous avez travaillé dur.", "it" to "Hai lavorato sodo.",
            "pt" to "Você trabalhou duro.", "ru" to "Ты хорошо поработал.", "ar" to "لقد عملت بجد.",
            "zh" to "你辛苦了。", "ja" to "よく頑張りました。", "ko" to "열심히 일했습니다.",
            "hi" to "आपने कड़ी मेहनत की।", "nl" to "Je hebt hard gewerkt.", "pl" to "Ciężej pracowałeś."
        ),

        "surpriseBox" to mapOf(
            "tr" to "SÜRPRİZ KUTU!", "en" to "SURPRISE BOX!", "es" to "¡CAJA SORPRESA!",
            "de" to "ÜBERRASCHUNGSBOX!", "fr" to "BOÎTE SURPRISE !", "it" to "SCATOLA SORPRESA!",
            "pt" to "CAIXA SURPRESA!", "ru" to "СЮРПРИЗНАЯ КОРОБКА!", "ar" to "صندوق مفاجأة!",
            "zh" to "惊喜箱！", "ja" to "サプライズボックス！", "ko" to "서프라이즈 박스!",
            "hi" to "सरप्राइज बॉक्स!", "nl" to "VERRASSINGSBOX!", "pl" to "PUŁAPKA NIESPODZIANKA!"
        ),

        "greatFocusReward" to mapOf(
            "tr" to "Harika odaklandın! Bir ödül buldun:", "en" to "Great focus session! You found a reward:", "es" to "¡Gran sesión de enfoque! Encontraste una recompensa:",
            "de" to "Tolle Fokussitzung! Du hast eine Belohnung gefunden:", "fr" to "Excellente session ! Vous avez trouvé une récompense :", "it" to "Ottima sessione! Hai trovato una ricompensa:",
            "pt" to "Ótima sessão de foco! Você encontrou uma recompensa:", "ru" to "Отличная сессия! Вы нашли награду:", "ar" to "جلسة تركيز رائعة! وجدت مكافأة:",
            "zh" to "很棒的专注会话！你找到了奖励：", "ja" to "素晴らしい集中セッション！報酬を見つけました：", "ko" to "훌륭한 집중 세션! 보상을 발견했습니다:",
            "hi" to "बढिया फोकस सत्र! आपको पुरस्कार मिला:", "nl" to "Geweldige focus sessie! Je vond een beloning:", "pl" to "Świetna sesja! Znalazłeś nagrodę:"
        ),

        "collectReward" to mapOf(
            "tr" to "ÖDÜLÜ AL", "en" to "COLLECT REWARD", "es" to "RECLAMAR RECOMPENSA",
            "de" to "BELONHUNG EINLÖSEN", "fr" to "RÉCUPÉRER RÉCOMPENSE", "it" to "RITIRA RICOMPENSA",
            "pt" to "COLETAR RECOMPENSA", "ru" to "ЗАБРАТЬ НАГРАДУ", "ar" to "اجمع المكافأة",
            "zh" to "领取奖励", "ja" to "報酬を受け取る", "ko" to "보상 수령",
            "hi" to "पुरस्कार लें", "nl" to "BELONING OPHALEN", "pl" to "ODEBIERZ NAGRODĘ"
        ),

        "systemUpdate" to mapOf(
            "tr" to "Sistem Güncellemesi", "en" to "System Update", "es" to "Actualización del sistema",
            "de" to "System-Update", "fr" to "Mise à jour du système", "it" to "Aggiornamento di sistema",
            "pt" to "Atualização do sistema", "ru" to "Обновление системы", "ar" to "تحديث النظام",
            "zh" to "系统更新", "ja" to "システムアップデート", "ko" to "시스템 업데이트",
            "hi" to "सिस्टम अपडेट", "nl" to "Systeemupdate", "pl" to "Aktualizacja systemu"
        ),

        "gotIt" to mapOf(
            "tr" to "Anladım", "en" to "Got it", "es" to "Entendido",
            "de" to "Verstanden", "fr" to "Compris", "it" to "Capito",
            "pt" to "Entendi", "ru" to "Понятно", "ar" to "فهمت",
            "zh" to "知道了", "ja" to "了解", "ko" to "알겠어",
            "hi" to "समझ गया", "nl" to "Begrepen", "pl" to "Zrozumiano"
        ),

        "quoteHistory" to mapOf(
            "tr" to "Söz Geçmişi", "en" to "Quote History", "es" to "Historial de citas",
            "de" to "Zitatverlauf", "fr" to "Historique des citations", "it" to "Cronologia citazioni",
            "pt" to "Histórico de citações", "ru" to "История цитат", "ar" to "سجل الاقتباسات",
            "zh" to "名言历史", "ja" to "名言履歴", "ko" to "명언 기록",
            "hi" to "उद्धरण इतिहास", "nl" to "Citaten geschiedenis", "pl" to "Historia cytatów"
        ),

        "durationMins" to mapOf(
            "tr" to "Süre (Dakika)", "en" to "Duration (Mins)", "es" to "Duración (Min)",
            "de" to "Dauer (Min)", "fr" to "Durée (Min)", "it" to "Durata (Min)",
            "pt" to "Duração (Min)", "ru" to "Длительность (Мин)", "ar" to "المدة (دقيقة)",
            "zh" to "时长（分钟）", "ja" to "時間（分）", "ko" to "시간 (분)",
            "hi" to "अवधि (मिनट)", "nl" to "Duur (Min)", "pl" to "Czas trwania (Min)"
        ),

        "virtualLibrary" to mapOf(
            "tr" to "Sanal Kütüphane", "en" to "VIRTUAL LIBRARY", "es" to "BIBLIOTECA VIRTUAL",
            "de" to "VIRTUELLE BIBLIOTHEK", "fr" to "BIBLIOTHÈQUE VIRTUELLE", "it" to "BIBLIOTECA VIRTUALE",
            "pt" to "BIBLIOTECA VIRTUAL", "ru" to "ВИРТУАЛЬНАЯ БИБЛИОТЕКА", "ar" to "مكتبة افتراضية",
            "zh" to "虚拟图书馆", "ja" to "バーチャルライブラリ", "ko" to "가상 도서관",
            "hi" to "वर्चुअल लाइब्रेरी", "nl" to "VIRTUELE BIBLIOTHEEK", "pl" to "WIRTUALNA BIBLIOTEKA"
        ),

        "libraryDesc" to mapOf(
            "tr" to "Dünya çapındaki üyelerle sessizce odaklan.", "en" to "Focus with global peers in a quiet space.", "es" to "Concéntrate con compañeros globales en un espacio tranquilo.",
            "de" to "Fokussiere mit weltweiten Peers in ruhiger Umgebung.", "fr" to "Concentrez-vous avec des pairs mondiaux dans un espace calme.", "it" to "Concentrati con peer globali in uno spazio tranquillo.",
            "pt" to "Concentre-se com colegas globais em um espaço silencioso.", "ru" to "Концентрируйтесь с коллегами со всего мира в тихом месте.", "ar" to "ركز مع أقران عالميين في مساحة هادئة.",
            "zh" to "与全球同伴在安静空间中专注。", "ja" to "世界中の仲間と静かな空間で集中。", "ko" to "전 세계 동료와 조용한 공간에서 집중하세요.",
            "hi" to "वैश्विक साथियों के साथ शांत स्थान पर ध्यान केंद्रित करें।", "nl" to "Focus met wereldwijde peers in een rustige ruimte.", "pl" to "Skup się z globalnymi rówieśnikami w cichej przestrzeni."
        ),

        "strictMode" to mapOf(
            "tr" to "SERT MOD", "en" to "STRICT MODE", "es" to "MODO ESTRICTO",
            "de" to "STRIKTER MODUS", "fr" to "MODE STRICT", "it" to "MODALITÀ STRETTA",
            "pt" to "MODO ESTRITO", "ru" to "СТРОГИЙ РЕЖИМ", "ar" to "الوضع الصارم",
            "zh" to "严格模式", "ja" to "ストリクトモード", "ko" to "엄격 모드",
            "hi" to "सख्त मोड", "nl" to "STRIKTE MODUS", "pl" to "TRYB ŚCISŁY"
        ),

        "autoDndActive" to mapOf(
            "tr" to "Otomatik DND (Rahatsız Etmeyin) aktif", "en" to "Auto DND (Do Not Disturb) active", "es" to "No Molestar automático activo",
            "de" to "Auto Nicht-Stören aktiv", "fr" to "Ne Pas Déranger auto actif", "it" to "Non Disturbare auto attivo",
            "pt" to "Não Perturbar automático ativo", "ru" to "Авто Не беспокоить активен", "ar" to "عدم الإزعاج التلقائي نشط",
            "zh" to "自动免打扰已激活", "ja" to "自動おやすみモード有効", "ko" to "자동 방해 금지 활성화",
            "hi" to "ऑटो डिस्टर्ब न करें सक्रिय", "nl" to "Auto Niet Storen actief", "pl" to "Auto Nie Przeszkadzać aktywne"
        ),

        "openingDoors" to mapOf(
            "tr" to "KÜTÜPHANE KAPILARI AÇILIYOR...", "en" to "OPENING LIBRARY DOORS...", "es" to "ABRIENDO PUERTAS...",
            "de" to "BIBLIOTHEKSTÜREN ÖFFNEN...", "fr" to "OUVERTURE DES PORTES...", "it" to "APERTURA PORTE...",
            "pt" to "ABRINDO PORTAS...", "ru" to "ОТКРЫТИЕ ДВЕРЕЙ...", "ar" to "فتح الأبواب...",
            "zh" to "正在打开大门...", "ja" to "ドアを開いています...", "ko" to "문을 여는 중...",
            "hi" to "दरवाजे खुल रहे हैं...", "nl" to "DEUREN OPENEN...", "pl" to "OTWIERANIE DRZWI..."
        ),

        "findingDesks" to mapOf(
            "tr" to "SESSİZ MASALAR BULUNUYOR...", "en" to "FINDING QUIET DESKS...", "es" to "BUSCANDO ESCRITORIOS SILENCIOSOS...",
            "de" to "SUCHE RUHIGE TISCHE...", "fr" to "RECHERCHE DE BUREAUX CALMES...", "it" to "RICERCA SCRIVANIE TRANQUILLE...",
            "pt" to "PROCURANDO MESAS SILIMIOSAS...", "ru" to "ПОИСК ТИХИХ СТОЛОВ...", "ar" to "البحث عن مكاتب هادئة...",
            "zh" to "寻找安静的座位...", "ja" to "静かなデスクを探しています...", "ko" to "조용한 책상 찾는 중...",
            "hi" to "शांत डेस्क खोज रहे हैं...", "nl" to "RUSTIGE TAFELS ZOEKEN...", "pl" to "SZUKANIE CICHYCH BIJADEK..."
        ),

        "joiningGroup" to mapOf(
            "tr" to "ÇALIŞMA GRUBUNA KATILINIYOR...", "en" to "JOINING STUDY GROUP...", "es" to "UNIÉNDOSE AL GRUPO...",
            "de" to "TRETSTUDIUMGRUPPE BEI...", "fr" to "REJOINT LE GROUPE D'ÉTUDE...", "it" to "ENTRO NEL GRUPPO DI STUDIO...",
            "pt" to "ENTRANDO NO GRUPO...", "ru" to "ПРИСОЕДИНЕНИЕ К ГРУППЕ...", "ar" to "الانضمام للمجموعة...",
            "zh" to "正在加入学习小组...", "ja" to "学習グループに参加中...", "ko" to "스터디 그룹 참여 중...",
            "hi" to "समूह में शामिल हो रहा है...", "nl" to "LID WORDEN VAN GROEP...", "pl" to "DOŁĄCZANIE DO GRUPY..."
        ),

        "libraryCore" to mapOf(
            "tr" to "KÜTÜPHANE MERKEZİ", "en" to "LIBRARY CORE", "es" to "NÚCLEO DE BIBLIOTECA",
            "de" to "BIBLIOTHEK-KERN", "fr" to "CŒUR DE BIBLIOTHÈQUE", "it" to "CUORE DELLA BIBLIOTECA",
            "pt" to "NÚCLEO DA BIBLIOTECA", "ru" to "ЯДРО БИБЛИОТЕКИ", "ar" to "نواة المكتبة",
            "zh" to "图书馆核心", "ja" to "ライブラリコア", "ko" to "도서관 코어",
            "hi" to "लाइब्रेरी कोर", "nl" to "BIBLIOTHEEK KERN", "pl" to "JĄDRO BIBLIOTEKI"
        ),

        "deepStudy" to mapOf(
            "tr" to "DERİN ÇALIŞMA OTURUMU", "en" to "DEEP STUDY SESSION", "es" to "SESIÓN DE ESTUDIO PROFUNDO",
            "de" to "TIEFE LERNSITZUNG", "fr" to "SESSION D'ÉTUDE APPROFONDIE", "it" to "SESSIONE DI STUDIO PROFONDO",
            "pt" to "SESSÃO DE ESTUDO PROFUNDO", "ru" to "СЕССИЯ ГЛУБОКОГО ИЗУЧЕНИЯ", "ar" to "جلسة دراسة عميقة",
            "zh" to "深度学习会话", "ja" to "ディープスタディセッション", "ko" to "딥 스터디 세션",
            "hi" to "गहन अध्ययन सत्र", "nl" to "DIEPE STUDIE SESSIE", "pl" to "SESJA GŁĘBOKIEJ NAUKI"
        ),

        "leaveLibrary" to mapOf(
            "tr" to "KÜTÜPHANEDEN AYRIL", "en" to "LEAVE LIBRARY", "es" to "SALIR DE LA BIBLIOTECA",
            "de" to "BIBLIOTHEK VERLASSEN", "fr" to "QUITTER LA BIBLIOTHÈQUE", "it" to "ESCI DALLA BIBLIOTECA",
            "pt" to "SAIR DA BIBLIOTECA", "ru" to "ПОКИНУТЬ БИБЛИОТЕКУ", "ar" to "مغادرة المكتبة",
            "zh" to "离开图书馆", "ja" to "ライブラリを出る", "ko" to "도서관 나가기",
            "hi" to "लाइब्रेरी छोड़ें", "nl" to "BIBLIOTHEK VERLATEN", "pl" to "OPUŚĆ BIBLIOTEKĘ"
        ),

        "statusDeepFocus" to mapOf(
            "tr" to "DURUM: DERİN_ODAK", "en" to "STATUS: DEEP_FOCUS", "es" to "ESTADO: ENFOQUE_PROFUNDO",
            "de" to "STATUS: TIEFE_FOKUS", "fr" to "STATUT: CONCENTRATION_PROFONDE", "it" to "STATO: CONCENTRAZIONE_PROFONDA",
            "pt" to "STATUS: FOCO_PROFUNDO", "ru" to "СТАТУС: ГЛУБОКАЯ_КОНЦЕНТРАЦИЯ", "ar" to "الحالة: تركيز_عميق",
            "zh" to "状态：深度专注", "ja" to "ステータス: ディープフォーカス", "ko" to "상태: 딥_포커스",
            "hi" to "स्थिति: गहन_फोकस", "nl" to "STATUS: DIEPE_FOCUS", "pl" to "STATUS: GŁĘBOKIE_SKUPIENIE"
        ),

        "micPermission" to mapOf(
            "tr" to "Sesli girdi için mikrofon izni gereklidir.", "en" to "Microphone permission required for voice input.", "es" to "Se requiere permiso de micrófono.",
            "de" to "Mikrofonberechtigung erforderlich.", "fr" to "Autorisation du microphone requise.", "it" to "Autorizzazione del microfono necessaria.",
            "pt" to "Permissão de microfone necessária.", "ru" to "Требуется разрешение на микрофон.", "ar" to "يلزم إذن الميكروفون.",
            "zh" to "需要麦克风权限。", "ja" to "マイクの許可が必要です。", "ko" to "마이크 권한이 필요합니다.",
            "hi" to "माइक्रोफ़ोन अनुमति आवश्यक है।", "nl" to "Microfoonmachtiging vereist.", "pl" to "Wymagane uprawnienie do mikrofonu."
        ),

        "aiAssistant" to mapOf(
            "tr" to "Yapay Zeka Asistanı", "en" to "AI Productivity Assistant", "es" to "Asistente de IA",
            "de" to "KI-Produktivitätsassistent", "fr" to "Assistant IA", "it" to "Assistente IA",
            "pt" to "Assistente de IA", "ru" to "ИИ-ассистент", "ar" to "مساعد الذكاء الاصطناعي",
            "zh" to "AI助手", "ja" to "AIアシスタント", "ko" to "AI 어시스턴트",
            "hi" to "एआई सहायक", "nl" to "AI-assistent", "pl" to "Asystent AI"
        ),

        "hiYimeBot" to mapOf(
            "tr" to "Merhaba, Ben YimeBot", "en" to "Hi, I'm YimeBot", "es" to "Hola, soy YimeBot",
            "de" to "Hi, ich bin YimeBot", "fr" to "Salut, je suis YimeBot", "it" to "Ciao, sono YimeBot",
            "pt" to "Olá, sou YimeBot", "ru" to "Привет, я YimeBot", "ar" to "مرحبا، أنا YimeBot",
            "zh" to "你好，我是YimeBot", "ja" to "こんにちは、YimeBotです", "ko" to "안녕, 나는 YimeBot이야",
            "hi" to "नमस्ते, मैं YimeBot हूं", "nl" to "Hoi, ik ben YimeBot", "pl" to "Cześć, jestem YimeBot"
        ),

        "newFocusTask" to mapOf(
            "tr" to "Yeni Odak Görevi", "en" to "New Focus Task", "es" to "Nueva tarea de enfoque",
            "de" to "Neue Fokus-Aufgabe", "fr" to "Nouvelle tâche de concentration", "it" to "Nuova attività di concentrazione",
            "pt" to "Nova tarefa de foco", "ru" to "Новая задача фокуса", "ar" to "مهمة تركيز جديدة",
            "zh" to "新专注任务", "ja" to "新しいフォーカスタスク", "ko" to "새 포커스 작업",
            "hi" to "नया फोकस कार्य", "nl" to "Nieuwe focustaak", "pl" to "Nowe zadanie skupienia"
        ),

        "createBtn" to mapOf(
            "tr" to "Oluştur", "en" to "Create", "es" to "Crear",
            "de" to "Erstellen", "fr" to "Créer", "it" to "Crea",
            "pt" to "Criar", "ru" to "Создать", "ar" to "إنشاء",
            "zh" to "创建", "ja" to "作成", "ko" to "생성",
            "hi" to "बनाएं", "nl" to "Maken", "pl" to "Utwórz"
        ),

        "todayLabel" to mapOf(
            "tr" to "Bugün:", "en" to "Today:", "es" to "Hoy:",
            "de" to "Heute:", "fr" to "Aujourd'hui :", "it" to "Oggi:",
            "pt" to "Hoje:", "ru" to "Сегодня:", "ar" to "اليوم:",
            "zh" to "今天：", "ja" to "今日:", "ko" to "오늘:",
            "hi" to "आज:", "nl" to "Vandaag:", "pl" to "Dziś:"
        ),

        "customDuration" to mapOf(
            "tr" to "Özel Süre:", "en" to "Custom Duration:", "es" to "Duración personalizada:",
            "de" to "Benutzerdefinierte Dauer:", "fr" to "Durée personnalisée :", "it" to "Durata personalizzata:",
            "pt" to "Duração personalizada:", "ru" to "Своя длительность:", "ar" to "مدة مخصصة:",
            "zh" to "自定义时长：", "ja" to "カスタム時間:", "ko" to "사용자 지정 시간:",
            "hi" to "कस्टम अवधि:", "nl" to "Aangepaste duur:", "pl" to "Niestandardowy czas:"
        ),

        "role" to mapOf(
            "tr" to "Rol", "en" to "Role", "es" to "Rol",
            "de" to "Rolle", "fr" to "Rôle", "it" to "Ruolo",
            "pt" to "Cargo", "ru" to "Роль", "ar" to "الدور",
            "zh" to "角色", "ja" to "役割", "ko" to "역할",
            "hi" to "भूमिका", "nl" to "Rol", "pl" to "Rola"
        ),

        "workTime" to mapOf(
            "tr" to "Çalışma", "en" to "Work Time", "es" to "Tiempo de trabajo",
            "de" to "Arbeitszeit", "fr" to "Temps de travail", "it" to "Tempo di lavoro",
            "pt" to "Tempo de trabalho", "ru" to "Рабочее время", "ar" to "وقت العمل",
            "zh" to "工作时间", "ja" to "労働時間", "ko" to "업무 시간",
            "hi" to "कार्य समय", "nl" to "Werktijd", "pl" to "Czas pracy"
        ),

        "productivityLabel" to mapOf(
            "tr" to "Verim", "en" to "Productivity", "es" to "Productividad",
            "de" to "Produktivität", "fr" to "Productivité", "it" to "Produttività",
            "pt" to "Produtividade", "ru" to "Продуктивность", "ar" to "الإنتاجية",
            "zh" to "生产力", "ja" to "生産性", "ko" to "생산성",
            "hi" to "उत्पादकता", "nl" to "Productiviteit", "pl" to "Produktywność"
        ),

        "xpContribution" to mapOf(
            "tr" to "XP Katkısı:", "en" to "XP Contribution:", "es" to "Contribución de XP:",
            "de" to "XP-Beitrag:", "fr" to "Contribution XP :", "it" to "Contributo XP:",
            "pt" to "Contribuição de XP:", "ru" to "Вклад в XP:", "ar" to "مساهمة XP:",
            "zh" to "XP贡献：", "ja" to "XP貢献:", "ko" to "XP 기여:",
            "hi" to "XP योगदान:", "nl" to "XP-bijdrage:", "pl" to "Wkład XP:"
        ),

        "teamShort" to mapOf(
            "tr" to "TAKIM", "en" to "TEAM", "es" to "EQUIPO",
            "de" to "TEAM", "fr" to "ÉQUIPE", "it" to "SQUADRA",
            "pt" to "EQUIPE", "ru" to "КОМАНДА", "ar" to "الفريق",
            "zh" to "团队", "ja" to "チーム", "ko" to "팀",
            "hi" to "टीम", "nl" to "TEAM", "pl" to "DRUŻYNA"
        ),

        "performanceAnalytics" to mapOf(
            "tr" to "PERFORMANS ANALİZİ", "en" to "PERFORMANCE ANALYTICS", "es" to "ANÁLISIS DE RENDIMIENTO",
            "de" to "LEISTUNGSANALYSE", "fr" to "ANALYSE DE PERFORMANCE", "it" to "ANALISI DELLE PRESTAZIONI",
            "pt" to "ANÁLISE DE DESEMPENHO", "ru" to "АНАЛИЗ ПРОИЗВОДИТЕЛЬНОСТИ", "ar" to "تحليل الأداء",
            "zh" to "性能分析", "ja" to "パフォーマンス分析", "ko" to "성과 분석",
            "hi" to "प्रदर्शन विश्लेषण", "nl" to "PRESTATIE-ANALYSE", "pl" to "ANALIZA WYNIKÓW"
        ),

        "focusShort" to mapOf(
            "tr" to "Odak", "en" to "Focus", "es" to "Enfoque",
            "de" to "Fokus", "fr" to "Concentration", "it" to "Concentrazione",
            "pt" to "Foco", "ru" to "Фокус", "ar" to "التركيز",
            "zh" to "专注", "ja" to "集中", "ko" to "집중",
            "hi" to "फोकस", "nl" to "Focus", "pl" to "Skupienie"
        ),

        "unlockedAssets" to mapOf(
            "tr" to "AÇILAN EŞYALAR", "en" to "UNLOCKED ASSETS", "es" to "RECURSOS DESBLOQUEADOS",
            "de" to "FREIGESCHALTETE OBJEKTE", "fr" to "RESSOURCES DÉBLOQUÉES", "it" to "RISORSE SBLOCCATE",
            "pt" to "RECURSOS DESBLOQUEADOS", "ru" to "РАЗБЛОКИРОВАННЫЕ АКТИВЫ", "ar" to "الأصول المفتوحة",
            "zh" to "已解锁资产", "ja" to "アンロック済みアセット", "ko" to "잠금 해제된 자산",
            "hi" to "अनलॉक की गई संपत्तियां", "nl" to "ONTGRENDELDE ITEMS", "pl" to "ODBLOKOWANE AKTYWA"
        ),

        "desks" to mapOf(
            "tr" to "Masa", "en" to "Desks", "es" to "Escritorios",
            "de" to "Tische", "fr" to "Bureaux", "it" to "Scrivanie",
            "pt" to "Mesas", "ru" to "Столы", "ar" to "مكاتب",
            "zh" to "桌", "ja" to "デスク", "ko" to "책상",
            "hi" to "डेस्क", "nl" to "Tafels", "pl" to "Biurka"
        ),

        "staff" to mapOf(
            "tr" to "Çalışan", "en" to "Staff", "es" to "Personal",
            "de" to "Mitarbeiter", "fr" to "Personnel", "it" to "Personale",
            "pt" to "Funcionários", "ru" to "Сотрудники", "ar" to "الموظفون",
            "zh" to "员工", "ja" to "スタッフ", "ko" to "직원",
            "hi" to "कर्मचारी", "nl" to "Personeel", "pl" to "Pracownicy"
        ),

        "level" to mapOf(
            "tr" to "Seviye", "en" to "Level", "es" to "Nivel",
            "de" to "Stufe", "fr" to "Niveau", "it" to "Livello",
            "pt" to "Nível", "ru" to "Уровень", "ar" to "المستوى",
            "zh" to "等级", "ja" to "レベル", "ko" to "레벨",
            "hi" to "स्तर", "nl" to "Niveau", "pl" to "Poziom"
        ),

        "monotaskingMode" to mapOf(
            "tr" to "TEK GÖREV MODU", "en" to "MONOTASKING MODE", "es" to "MONOTAREA",
            "de" to "MONOTASKING-MODUS", "fr" to "MONOTÂCHE", "it" to "MONOATTIVITÀ",
            "pt" to "MONOTAREFA", "ru" to "РЕЖИМ ОДНОЙ ЗАДАЧИ", "ar" to "وضع مهمة واحدة",
            "zh" to "单任务模式", "ja" to "モノタスキングモード", "ko" to "단일 작업 모드",
            "hi" to "एकल कार्य मोड", "nl" to "MONOTASKING MODUS", "pl" to "TRYB JEDNEGO ZADANIA"
        ),

        "completeTask" to mapOf(
            "tr" to "GÖREVİ TAMAMLA", "en" to "COMPLETE TASK", "es" to "COMPLETAR TAREA",
            "de" to "AUFGABE ABSCHLIESSEN", "fr" to "TERMINER LA TÂCHE", "it" to "COMPLETA ATTIVITÀ",
            "pt" to "CONCLUIR TAREFA", "ru" to "ЗАВЕРШИТЬ ЗАДАЧУ", "ar" to "إكمال المهمة",
            "zh" to "完成任务", "ja" to "タスク完了", "ko" to "작업 완료",
            "hi" to "कार्य पूर्ण करें", "nl" to "TAAK VOLTOOIEN", "pl" to "UKOŃCZ ZADANIE"
        ),

        "exitBtn" to mapOf(
            "tr" to "ÇIK", "en" to "EXIT", "es" to "SALIR",
            "de" to "EXIT", "fr" to "SORTIR", "it" to "ESCI",
            "pt" to "SAIR", "ru" to "ВЫХОД", "ar" to "خروج",
            "zh" to "退出", "ja" to "終了", "ko" to "종료",
            "hi" to "बाहर", "nl" to "EXIT", "pl" to "WYJDŹ"
        ),

        "morningBriefing" to mapOf(
            "tr" to "Sabah Brifingi", "en" to "Morning Briefing", "es" to "Informe matutino",
            "de" to "Morgenbriefing", "fr" to "Briefing du matin", "it" to "Briefing del mattino",
            "pt" to "Briefing matinal", "ru" to "Утренний брифинг", "ar" to "نشرة الصباح",
            "zh" to "晨间简报", "ja" to "モーニングブリーフィング", "ko" to "모닝 브리핑",
            "hi" to "सुबह की ब्रीफिंग", "nl" to "Ochtendbriefing", "pl" to "Poranna odprawa"
        ),

        "analyzingDay" to mapOf(
            "tr" to "YimeBot gününü analiz ediyor...", "en" to "YimeBot is analyzing your day...", "es" to "YimeBot analiza tu día...",
            "de" to "YimeBot analysiert deinen Tag...", "fr" to "YimeBot analyse votre journée...", "it" to "YimeBot analizza la tua giornata...",
            "pt" to "YimeBot analisando seu dia...", "ru" to "YimeBot анализирует ваш день...", "ar" to "YimeBot يحلل يومك...",
            "zh" to "YimeBot正在分析你的一天...", "ja" to "YimeBotが一日を分析中...", "ko" to "YimeBot이 하루를 분석 중...",
            "hi" to "YimeBot आपका दिन विश्लेषण कर रहा है...", "nl" to "YimeBot analyseert je dag...", "pl" to "YimeBot analizuje twój dzień..."
        ),

        "letsWork" to mapOf(
            "tr" to "BAŞLAYALIM!", "en" to "LET'S WORK!", "es" to "¡EMPECEMOS!",
            "de" to "LOS GEHT'S!", "fr" to "ON COMMENCE !", "it" to "INIZIAMO!",
            "pt" to "VAMOS!", "ru" to "НАЧНЁМ!", "ar" to "هيا نبدأ!",
            "zh" to "开始吧！", "ja" to "さあ始めよう！", "ko" to "시작하자!",
            "hi" to "चलो शुरू करें!", "nl" to "AAN DE SLAG!", "pl" to "ZACZYNAJMY!"
        ),

        "decisionSpinner" to mapOf(
            "tr" to "Karar Çarkı", "en" to "Decision Spinner", "es" to "Ruleta de decisión",
            "de" to "Entscheidungsrad", "fr" to "Roue de décision", "it" to "Ruota della decisione",
            "pt" to "Roleta de decisão", "ru" to "Колесо решения", "ar" to "عجلة القرار",
            "zh" to "决策轮盘", "ja" to "デシジョンスピナー", "ko" to "결정 룰렛",
            "hi" to "निर्णय चक्र", "nl" to "Beslissingsrad", "pl" to "Koło decyzyjne"
        ),

        "fateDecide" to mapOf(
            "tr" to "Kaderin bir sonraki görevini seçmesine izin ver!", "en" to "Let the fate decide your next task!", "es" to "¡Deja que el destino decida tu próxima tarea!",
            "de" to "Lass das Schicksal deine nächste Aufgabe entscheiden!", "fr" to "Laissez le destin décider votre prochaine tâche !", "it" to "Lascia che il fato decida la tua prossima attività!",
            "pt" to "Deixe o destino decidir sua próxima tarefa!", "ru" to "Пусть судьба решит вашу следующую задачу!", "ar" to "دع القدر يقرر مهمتك التالية!",
            "zh" to "让命运决定你的下一个任务！", "ja" to "運命に次のタスクを決めさせよう！", "ko" to "운명이 다음 작업을 결정하게 하세요!",
            "hi" to "भाग्य को आपका अगला कार्य तय करने दें!", "nl" to "Laat het lot je volgende taak bepalen!", "pl" to "Pozwól losowi wybrać następne zadanie!"
        ),

        "forTask" to mapOf(
            "tr" to "GÖREV:", "en" to "FOR TASK:", "es" to "PARA TAREA:",
            "de" to "FÜR AUFGABE:", "fr" to "POUR TÂCHE :", "it" to "PER ATTIVITÀ:",
            "pt" to "PARA TAREFA:", "ru" to "ДЛЯ ЗАДАЧИ:", "ar" to "للمهمة:",
            "zh" to "任务：", "ja" to "タスク:", "ko" to "작업:",
            "hi" to "कार्य के लिए:", "nl" to "VOOR TAAK:", "pl" to "DLA ZADANIA:"
        ),

        "letsGo" to mapOf(
            "tr" to "HADİ BAŞLAYALIM!", "en" to "LET'S GO!", "es" to "¡VAMOS!",
            "de" to "LOS!", "fr" to "ALLONS-Y !", "it" to "ANDIAMO!",
            "pt" to "VAMOS!", "ru" to "ВПЕРЁД!", "ar" to "هيا بنا!",
            "zh" to "出发！", "ja" to "行こう！", "ko" to "가자!",
            "hi" to "चलो चलें!", "nl" to "LATEN WE GAAN!", "pl" to "DALEJ!"
        ),

        "dailyPlan" to mapOf(
            "tr" to "GÜNLÜK PLAN", "en" to "DAILY PLAN", "es" to "PLAN DIARIO",
            "de" to "TAGESPLAN", "fr" to "PLAN DU JOUR", "it" to "PIANO GIORNALIERO",
            "pt" to "PLANO DIÁRIO", "ru" to "ДНЕВНОЙ ПЛАН", "ar" to "خطة يومية",
            "zh" to "每日计划", "ja" to "デイリープラン", "ko" to "일일 계획",
            "hi" to "दैनिक योजना", "nl" to "DAGELIJKS PLAN", "pl" to "PLAN DNIA"
        ),

        "noPlansYet" to mapOf(
            "tr" to "Henüz bir plan yok.", "en" to "No plans yet.", "es" to "Aún no hay planes.",
            "de" to "Noch keine Pläne.", "fr" to "Pas encore de plans.", "it" to "Nessun piano ancora.",
            "pt" to "Sem planos ainda.", "ru" to "Планов пока нет.", "ar" to "لا توجد خطط بعد.",
            "zh" to "暂无计划。", "ja" to "まだ計画なし。", "ko" to "아직 계획 없음.",
            "hi" to "अभी कोई योजना नहीं।", "nl" to "Nog geen plannen.", "pl" to "Brak planów."
        ),

        "quickAdd" to mapOf(
            "tr" to "HIZLI EKLE", "en" to "QUICK ADD", "es" to "AÑADIR RÁPIDO",
            "de" to "SCHNELL HINZUFÜGEN", "fr" to "AJOUT RAPIDE", "it" to "AGGIUNGI VELOCE",
            "pt" to "ADICIONAR RÁPIDO", "ru" to "БЫСТРО ДОБАВИТЬ", "ar" to "إضافة سريعة",
            "zh" to "快速添加", "ja" to "クイック追加", "ko" to "빠른 추가",
            "hi" to "त्वरित जोड़ें", "nl" to "SNEL TOEVOEGEN", "pl" to "SZYBKO DODAJ"
        ),

        "command" to mapOf(
            "tr" to "KOMUT", "en" to "COMMAND", "es" to "COMANDO",
            "de" to "BEFEHL", "fr" to "COMMANDE", "it" to "COMANDO",
            "pt" to "COMANDO", "ru" to "КОМАНДА", "ar" to "أمر",
            "zh" to "命令", "ja" to "コマンド", "ko" to "명령",
            "hi" to "आदेश", "nl" to "COMMANDO", "pl" to "POLECENIE"
        ),

        "whatNeedsDoing" to mapOf(
            "tr" to "Ne yapılması gerekiyor?", "en" to "What needs to be done?", "es" to "¿Qué hay que hacer?",
            "de" to "Was muss getan werden?", "fr" to "Que faut-il faire ?", "it" to "Cosa deve essere fatto?",
            "pt" to "O que precisa ser feito?", "ru" to "Что нужно сделать?", "ar" to "ما الذي يجب فعله؟",
            "zh" to "需要做什么？", "ja" to "何をすべきか？", "ko" to "무엇을 해야 하나?",
            "hi" to "क्या करना है?", "nl" to "Wat moet er gedaan worden?", "pl" to "Co trzeba zrobić?"
        ),

        "doneUpper" to mapOf(
            "tr" to "TAMAM", "en" to "DONE", "es" to "LISTO",
            "de" to "FERTIG", "fr" to "TERMINÉ", "it" to "FATTO",
            "pt" to "PRONTO", "ru" to "ГОТОВО", "ar" to "تم",
            "zh" to "完成", "ja" to "完了", "ko" to "완료",
            "hi" to "पूर्ण", "nl" to "KLAAR", "pl" to "GOTOWE"
        ),

        "aiTaskSlicer" to mapOf(
            "tr" to "AI Görev Parçalayıcı", "en" to "AI Task Slicer", "es" to "Divisor de tareas IA",
            "de" to "KI-Aufgabenteiler", "fr" to "Découpeur de tâches IA", "it" to "Divisore di attività IA",
            "pt" to "Divisor de tarefas IA", "ru" to "ИИ-разделитель задач", "ar" to "مقسم المهام بالذكاء الاصطناعي",
            "zh" to "AI任务切分器", "ja" to "AIタスクスライサー", "ko" to "AI 작업 분할기",
            "hi" to "एआई कार्य विभाजक", "nl" to "AI taakverdeler", "pl" to "AI dzielnik zadań"
        ),

        "slicingAdhd" to mapOf(
            "tr" to "DEHB dostu adımlara bölünüyor...", "en" to "Slicing with ADHD brain in mind...", "es" to "Dividiendo con cerebro TDAH...",
            "de" to "Aufteilung mit ADHS-Gehirn...", "fr" to "Découpage adapté au TDAH...", "it" to "Divisione con cervello ADHD...",
            "pt" to "Dividindo com cérebro TDAH...", "ru" to "Разделение с учётом СДВГ...", "ar" to "تقسيم مع مراعاة اضطراب فرط الحركة...",
            "zh" to "按ADHD大脑方式切分中...", "ja" to "ADHD脳に合わせて分割中...", "ko" to "ADHD 뇌에 맞게 분할 중...",
            "hi" to "ADHD दिमाग के अनुसार विभाजित कर रहा है...", "nl" to "Verdelen met ADHD-brein in gedachten...", "pl" to "Dzielenie z myślą o ADHD..."
        ),

        "waterReminderInline" to mapOf(
            "tr" to "Su Hatırlatıcı", "en" to "Water Reminder", "es" to "Recordatorio de Agua",
            "de" to "Wasser-Erinnerung", "fr" to "Rappel d'eau", "it" to "Promemoria Acqua",
            "pt" to "Lembrete de Água", "ru" to "Напоминание о воде", "ar" to "تذكير الماء",
            "zh" to "饮水提醒", "ja" to "水分リマインダー", "ko" to "물 알림",
            "hi" to "पानी रिमाइंडर", "nl" to "Waterherinnering", "pl" to "Przypomnienie wody"
        ),

        "noNewNotifs" to mapOf(
            "tr" to "Yeni bildirim yok.", "en" to "No new notifications.", "es" to "No hay notificaciones nuevas.",
            "de" to "Keine neuen Benachrichtigungen.", "fr" to "Pas de nouvelles notifications.", "it" to "Nessuna nuova notifica.",
            "pt" to "Sem novas notificações.", "ru" to "Нет новых уведомлений.", "ar" to "لا إشعارات جديدة.",
            "zh" to "没有新通知。", "ja" to "新着通知なし。", "ko" to "새 알림 없음.",
            "hi" to "कोई नई सूचना नहीं।", "nl" to "Geen nieuwe meldingen.", "pl" to "Brak nowych powiadomień."
        ),

        "game_stroop_name" to mapOf(
            "tr" to "Stroop Testi", "en" to "Stroop Test", "es" to "Prueba Stroop",
            "de" to "Stroop-Test", "fr" to "Test de Stroop", "it" to "Test di Stroop",
            "pt" to "Teste de Stroop", "ru" to "Тест Струпа", "ar" to "اختبار ستروب",
            "zh" to "斯特鲁普测试", "ja" to "ストループテスト", "ko" to "스트루프 테스트",
            "hi" to "स्ट्रूप टेस्ट", "nl" to "Stroop-test", "pl" to "Test Stroopa"
        ),
        "game_stroop_desc" to mapOf(
            "tr" to "Odaklanma ve Renk Algısı", "en" to "Focus & Color Perception", "es" to "Enfoque y Percepción del Color",
            "de" to "Fokus & Farbwahrnehmung", "fr" to "Concentration & Perception des Couleurs", "it" to "Focus e Percezione del Colore",
            "pt" to "Foco e Percepção de Cores", "ru" to "Фокус и восприятие цвета", "ar" to "التركيز وإدراك الألوان",
            "zh" to "专注与颜色感知", "ja" to "集中力と色知覚", "ko" to "집중력과 색 인지",
            "hi" to "फोकस और रंग धारणा", "nl" to "Focus en kleurwaarneming", "pl" to "Skupienie i percepcja kolorów"
        ),
        "game_maze_name" to mapOf(
            "tr" to "Labirent Serüveni", "en" to "Maze Adventure", "es" to "Aventura del Laberinto",
            "de" to "Labyrinth-Abenteuer", "fr" to "Aventure du Labyrinthe", "it" to "Avventura nel Labirinto",
            "pt" to "Aventura no Labirinto", "ru" to "Приключение в лабиринте", "ar" to "مغامرة المتاهة",
            "zh" to "迷宫冒险", "ja" to "迷宮アドベンチャー", "ko" to "미로 모험",
            "hi" to "भूलभुलैया रोमांच", "nl" to "Doolhofavontuur", "pl" to "Przygoda w Labiryncie"
        ),
        "game_maze_desc" to mapOf(
            "tr" to "Planlama ve Stratejik Dikkat", "en" to "Planning & Strategic Focus", "es" to "Planificación y Enfoque Estratégico",
            "de" to "Planung & Strategischer Fokus", "fr" to "Planification et Concentration Stratégique", "it" to "Pianificazione e Focus Strategico",
            "pt" to "Planeamento e Foco Estratégico", "ru" to "Планирование и стратегический фокус", "ar" to "التخطيط والتركيز الاستراتيجي",
            "zh" to "规划与战略专注", "ja" to "計画と戦略的集中", "ko" to "계획과 전략적 집중",
            "hi" to "योजना और रणनीतिक फोकस", "nl" to "Planning en strategische focus", "pl" to "Planowanie i strategiczne skupienie"
        ),
        "game_puzzle_name" to mapOf(
            "tr" to "Görsel Yapboz", "en" to "Sliding Puzzle", "es" to "Rompecabezas Deslizante",
            "de" to "Schiebepuzzle", "fr" to "Casse-tête coulissant", "it" to "Puzzle Scorrevole",
            "pt" to "Quebra-cabeça Deslizante", "ru" to "Сдвижная головоломка", "ar" to "أحجية منزلقة",
            "zh" to "滑动拼图", "ja" to "スライドパズル", "ko" to "슬라이드 퍼즐",
            "hi" to "स्लाइडिंग पज़ल", "nl" to "Schuifpuzzel", "pl" to "Puzzle przesuwne"
        ),
        "game_puzzle_desc" to mapOf(
            "tr" to "Mekansal Zeka ve Odak", "en" to "Spatial Intelligence & Focus", "es" to "Inteligencia Espacial y Enfoque",
            "de" to "Räumliche Intelligenz & Fokus", "fr" to "Intelligence Spatiale et Concentration", "it" to "Intelligenza Spaziale e Focus",
            "pt" to "Inteligência Espacial e Foco", "ru" to "Пространственный интеллект и фокус", "ar" to "الذكاء المكاني والتركيز",
            "zh" to "空间智能与专注", "ja" to "空間認識と集中力", "ko" to "공간 지능과 집중",
            "hi" to "स्थानिक बुद्धि और फोकस", "nl" to "Ruimtelijke intelligentie en focus", "pl" to "Inteligencja przestrzenna i skupienie"
        ),
        "game_cube_count_name" to mapOf(
            "tr" to "Küp Takibi", "en" to "Cube Count", "es" to "Conteo de Cubos",
            "de" to "Würfelzählen", "fr" to "Compte de Cubes", "it" to "Conteggio Cubi",
            "pt" to "Contagem de Cubos", "ru" to "Подсчёт кубов", "ar" to "عد المكعبات",
            "zh" to "数方块", "ja" to "キューブカウント", "ko" to "큐브 세기",
            "hi" to "घन गणना", "nl" to "Blokken tellen", "pl" to "Liczenie Kostek"
        ),
        "game_cube_count_desc" to mapOf(
            "tr" to "Görsel Sayım ve Dikkat", "en" to "Visual Counting & Attention", "es" to "Conteo Visual y Atención",
            "de" to "Visuelles Zählen & Aufmerksamkeit", "fr" to "Comptage Visuel et Attention", "it" to "Conteggio Visivo e Attenzione",
            "pt" to "Contagem Visual e Atenção", "ru" to "Визуальный счёт и внимание", "ar" to "العد البصري والانتباه",
            "zh" to "视觉计数与注意力", "ja" to "視覚的カウントと注意力", "ko" to "시각적 카운팅과 주의력",
            "hi" to "दृश्य गणना और ध्यान", "nl" to "Visueel tellen en aandacht", "pl" to "Wizualne liczenie i uwaga"
        ),
        "game_archer_name" to mapOf(
            "tr" to "Okçu Terminali", "en" to "Archer Terminal", "es" to "Terminal de Arquero",
            "de" to "Bogenschützen-Terminal", "fr" to "Terminal d'Archer", "it" to "Terminale dell'Arciere",
            "pt" to "Terminal do Arqueiro", "ru" to "Терминал Лучника", "ar" to "محطة الرامي",
            "zh" to "射手终端", "ja" to "アーチャーターミナル", "ko" to "아처 터미널",
            "hi" to "तीरंदाज़ टर्मिनल", "nl" to "Boogschutterterminal", "pl" to "Terminal Łucznika"
        ),
        "game_archer_desc" to mapOf(
            "tr" to "Zamanlama ve Hedef Odaklama", "en" to "Timing & Target Focus", "es" to "Precisión y Enfoque al Objetivo",
            "de" to "Timing & Zielfokus", "fr" to "Timing et Concentration sur la Cible", "it" to "Tempismo e Focus sul Bersaglio",
            "pt" to "Tempo e Foco no Alvo", "ru" to "Тайминг и фокус на цели", "ar" to "التوقيت والتركيز على الهدف",
            "zh" to "时机与目标专注", "ja" to "タイミングとターゲット集中", "ko" to "타이밍과 타겟 집중",
            "hi" to "समय और लक्ष्य फोकस", "nl" to "Timing en gerichte focus", "pl" to "Wyczucie czasu i celowanie"
        ),
        "game_sudoku_name" to mapOf(
            "tr" to "Sudoku", "en" to "Sudoku", "es" to "Sudoku",
            "de" to "Sudoku", "fr" to "Sudoku", "it" to "Sudoku",
            "pt" to "Sudoku", "ru" to "Судоку", "ar" to "سودوكو",
            "zh" to "数独", "ja" to "数独", "ko" to "스도쿠",
            "hi" to "सुडोकू", "nl" to "Sudoku", "pl" to "Sudoku"
        ),
        "game_sudoku_desc" to mapOf(
            "tr" to "Sayısal Mantık ve Odak", "en" to "Numerical Logic & Focus", "es" to "Lógica Numérica y Enfoque",
            "de" to "Numerische Logik & Fokus", "fr" to "Logique Numérique et Concentration", "it" to "Logica Numerica e Focus",
            "pt" to "Lógica Numérica e Foco", "ru" to "Числовая логика и фокус", "ar" to "المنطق الرقمي والتركيز",
            "zh" to "数理逻辑与专注", "ja" to "数理論理と集中", "ko" to "수리 논리와 집중",
            "hi" to "संख्यात्मक तर्क और फोकस", "nl" to "Numerieke logica en focus", "pl" to "Logika liczb i skupienie"
        ),
        "game_word_name" to mapOf(
            "tr" to "Kelime Avcısı", "en" to "Word Scramble", "es" to "Cazador de Palabras",
            "de" to "Wortwürfel", "fr" to "Mots Mêlés", "it" to "Cacciatore di Parole",
            "pt" to "Caçador de Palavras", "ru" to "Охотник за словами", "ar" to "صياد الكلمات",
            "zh" to "单词猎手", "ja" to "ワードスクランブル", "ko" to "단어 사냥꾼",
            "hi" to "शब्द शिकारी", "nl" to "Woordenjager", "pl" to "Łowca Słów"
        ),
        "game_word_desc" to mapOf(
            "tr" to "Sözel Zeka ve Hız", "en" to "Verbal Intelligence & Speed", "es" to "Inteligencia Verbal y Velocidad",
            "de" to "Verbale Intelligenz & Geschwindigkeit", "fr" to "Intelligence Verbale et Vitesse", "it" to "Intelligenza Verbale e Velocità",
            "pt" to "Inteligência Verbal e Velocidade", "ru" to "Вербальный интеллект и скорость", "ar" to "الذكاء اللفظي والسرعة",
            "zh" to "语言智能与速度", "ja" to "言語知能とスピード", "ko" to "언어 지능과 속도",
            "hi" to "मौखिक बुद्धि और गति", "nl" to "Verbale intelligentie en snelheid", "pl" to "Inteligencja werbalna i szybkość"
        ),
        "game_math_name" to mapOf(
            "tr" to "Matematik Fırtınası", "en" to "Math Storm", "es" to "Tormenta Matemática",
            "de" to "Mathe-Sturm", "fr" to "Tempête Mathématique", "it" to "Tempesta Matematica",
            "pt" to "Tempestade Matemática", "ru" to "Математический шторм", "ar" to "عاصفة الرياضيات",
            "zh" to "数学风暴", "ja" to "マスストーム", "ko" to "수학 폭풍",
            "hi" to "गणित तूफान", "nl" to "Wiskundestorm", "pl" to "Burza Matematyczna"
        ),
        "game_math_desc" to mapOf(
            "tr" to "Dört İşlem ve Hız", "en" to "Math Speed & Mental Focus", "es" to "Rapidez Matemática y Enfoque",
            "de" to "Rechentempo & Mentale Konzentration", "fr" to "Vitesse Mathématique et Concentration Mentale", "it" to "Velocità Matematica e Focus Mentale",
            "pt" to "Velocidade Matemática e Foco Mental", "ru" to "Скорость счёта и ментальный фокус", "ar" to "السرعة الرياضية والتركيز الذهني",
            "zh" to "数学速度与心算专注", "ja" to "計算スピードと精神集中", "ko" to "수학 속도와 정신 집중",
            "hi" to "गणित गति और मानसिक फोकस", "nl" to "Rekensnelheid en mentale focus", "pl" to "Szybkość matematyczna i skupienie umysłowe"
        ),
        "game_spot_diff_name" to mapOf(
            "tr" to "Farkı Bul", "en" to "Spot Difference", "es" to "Encuentra la Diferencia",
            "de" to "Finde den Unterschied", "fr" to "Trouve la Différence", "it" to "Trova le Differenze",
            "pt" to "Encontre a Diferença", "ru" to "Найди отличия", "ar" to "اكتشف الاختلاف",
            "zh" to "找不同", "ja" to "間違い探し", "ko" to "차이 찾기",
            "hi" to "अंतर खोजें", "nl" to "Vind het Verschil", "pl" to "Znajdź Różnicę"
        ),
        "game_spot_diff_desc" to mapOf(
            "tr" to "Görsel Tarama ve Dikkat", "en" to "Visual Scanning & Focus", "es" to "Escaneo Visual y Enfoque",
            "de" to "Visuelles Scannen & Fokus", "fr" to "Balayage Visuel et Concentration", "it" to "Scansione Visiva e Focus",
            "pt" to "Varredura Visual e Foco", "ru" to "Визуальное сканирование и фокус", "ar" to "المسح البصري والتركيز",
            "zh" to "视觉扫描与专注", "ja" to "視覚スキャンと集中", "ko" to "시각 스캐닝과 집중",
            "hi" to "दृश्य स्कैनिंग और फोकस", "nl" to "Visueel scannen en focus", "pl" to "Skanowanie wizualne i skupienie"
        ),
        "game_memory_matrix_name" to mapOf(
            "tr" to "Hafıza Matrisi", "en" to "Memory Matrix", "es" to "Matriz de Memoria",
            "de" to "Gedächtnismatrix", "fr" to "Matrice de Mémoire", "it" to "Matrice di Memoria",
            "pt" to "Matriz de Memória", "ru" to "Матрица памяти", "ar" to "مصفوفة الذاكرة",
            "zh" to "记忆矩阵", "ja" to "メモリーマトリックス", "ko" to "메모리 매트릭스",
            "hi" to "स्मृति मैट्रिक्स", "nl" to "Geheugenmatrix", "pl" to "Macierz Pamięci"
        ),
        "game_memory_matrix_desc" to mapOf(
            "tr" to "Görsel-Mekansal Bellek", "en" to "Visual-Spatial Memory", "es" to "Memoria Visuoespacial",
            "de" to "Visuell-Räumliches Gedächtnis", "fr" to "Mémoire Visuospatiale", "it" to "Memoria Visuo-Spaziale",
            "pt" to "Memória Visuo-Espacial", "ru" to "Визуально-пространственная память", "ar" to "الذاكرة البصرية المكانية",
            "zh" to "视觉空间记忆", "ja" to "視覚空間記憶", "ko" to "시공간 기억력",
            "hi" to "दृश्य-स्थानिक स्मृति", "nl" to "Visueel-ruimtelijk geheugen", "pl" to "Pamięć wzrokowo-przestrzenna"
        ),
        "game_find_ball_name" to mapOf(
            "tr" to "Bardak Bulmacası", "en" to "Find Ball", "es" to "Juego de Copas",
            "de" to "Kugel finden", "fr" to "Trouve la Balle", "it" to "Trova la Pallina",
            "pt" to "Encontre a Bola", "ru" to "Найди шар", "ar" to "اعثر على الكرة",
            "zh" to "找球", "ja" to "ボールを探せ", "ko" to "공 찾기",
            "hi" to "गेंद खोजें", "nl" to "Vind de Bal", "pl" to "Znajdź Kulę"
        ),
        "game_find_ball_desc" to mapOf(
            "tr" to "Görsel Takip ve Odak", "en" to "Visual Tracking & Focus", "es" to "Rastreo Visual y Enfoque",
            "de" to "Visuelles Tracking & Fokus", "fr" to "Suivi Visuel et Concentration", "it" to "Tracciamento Visivo e Focus",
            "pt" to "Rastreamento Visual e Foco", "ru" to "Визуальное отслеживание и фокус", "ar" to "التتبع البصري والتركيز",
            "zh" to "视觉追踪与专注", "ja" to "視覚追跡と集中", "ko" to "시각 추적과 집중",
            "hi" to "दृश्य ट्रैकिंग और फोकस", "nl" to "Visueel volgen en focus", "pl" to "Śledzenie wzrokowe i skupienie"
        ),
        "game_iq_name" to mapOf(
            "tr" to "IQ Testi", "en" to "IQ Test", "es" to "Prueba de CI",
            "de" to "IQ-Test", "fr" to "Test de QI", "it" to "Test del QI",
            "pt" to "Teste de QI", "ru" to "Тест IQ", "ar" to "اختبار الذكاء",
            "zh" to "智商测试", "ja" to "IQテスト", "ko" to "IQ 테스트",
            "hi" to "आईक्यू टेस्ट", "nl" to "IQ-test", "pl" to "Test IQ"
        ),
        "game_iq_desc" to mapOf(
            "tr" to "Mantıksal Akıl Yürütme", "en" to "Logical Reasoning", "es" to "Razonamiento Lógico",
            "de" to "Logisches Denken", "fr" to "Raisonnement Logique", "it" to "Ragionamento Logico",
            "pt" to "Raciocínio Lógico", "ru" to "Логическое мышление", "ar" to "التفكير المنطقي",
            "zh" to "逻辑推理", "ja" to "論理的推論", "ko" to "논리적 추론",
            "hi" to "तार्किक तर्क", "nl" to "Logisch redeneren", "pl" to "Logiczne myślenie"
        ),
        "game_pattern_name" to mapOf(
            "tr" to "Desen Tekrarı", "en" to "Pattern Repeat", "es" to "Repetición de Patrón",
            "de" to "Musterwiederholung", "fr" to "Répétition de Motif", "it" to "Ripeti il Pattern",
            "pt" to "Repetição de Padrão", "ru" to "Повтор узора", "ar" to "تكرار النمط",
            "zh" to "图案重复", "ja" to "パターンリピート", "ko" to "패턴 반복",
            "hi" to "पैटर्न दोहराव", "nl" to "Patroon herhalen", "pl" to "Powtarzanie Wzoru"
        ),
        "game_pattern_desc" to mapOf(
            "tr" to "Hafıza ve Sıralı Dikkat", "en" to "Memory & Sequential Focus", "es" to "Memoria y Enfoque Secuencial",
            "de" to "Gedächtnis & Sequenzieller Fokus", "fr" to "Mémoire et Concentration Séquentielle", "it" to "Memoria e Focus Sequenziale",
            "pt" to "Memória e Foco Sequencial", "ru" to "Память и последовательный фокус", "ar" to "الذاكرة والتركيز التسلسلي",
            "zh" to "记忆与顺序专注", "ja" to "記憶と順次的集中", "ko" to "기억과 순차적 집중",
            "hi" to "स्मृति और क्रमिक फोकस", "nl" to "Geheugen en sequentiële focus", "pl" to "Pamięć i sekwencyjne skupienie"
        ),
        "game_ring_nail_name" to mapOf(
            "tr" to "Halka ve Çivi", "en" to "Ring & Nail", "es" to "Anillo y Clavo",
            "de" to "Ring & Nagel", "fr" to "Anneau & Clou", "it" to "Anello & Chiodo",
            "pt" to "Anel & Prego", "ru" to "Кольцо и гвоздь", "ar" to "الحلقة والمسمار",
            "zh" to "套圈钉子", "ja" to "リング＆ネイル", "ko" to "링과 못",
            "hi" to "छल्ला और कील", "nl" to "Ring & Spijker", "pl" to "Pierścień i Gwóźdź"
        ),
        "game_ring_nail_desc" to mapOf(
            "tr" to "Zamanlama ve Yerçekimi", "en" to "Timing & Gravity", "es" to "Tiempo y Gravedad",
            "de" to "Timing & Schwerkraft", "fr" to "Timing et Gravité", "it" to "Tempismo e Gravità",
            "pt" to "Tempo e Gravidade", "ru" to "Тайминг и гравитация", "ar" to "التوقيت والجاذبية",
            "zh" to "时机与重力", "ja" to "タイミングと重力", "ko" to "타이밍과 중력",
            "hi" to "समय और गुरुत्वाकर्षण", "nl" to "Timing en zwaartekracht", "pl" to "Wyczucie czasu i grawitacja"
        ),
        "game_cube_tower_name" to mapOf(
            "tr" to "Küp Kulesi", "en" to "Cube Tower", "es" to "Torre de Cubos",
            "de" to "Würfelturm", "fr" to "Tour de Cubes", "it" to "Torre di Cubi",
            "pt" to "Torre de Cubos", "ru" to "Башня кубов", "ar" to "برج المكعبات",
            "zh" to "方块塔", "ja" to "キューブタワー", "ko" to "큐브 타워",
            "hi" to "घन टावर", "nl" to "Blokkentoren", "pl" to "Wieża z Kostek"
        ),
        "game_cube_tower_desc" to mapOf(
            "tr" to "Denge ve Hassas Zamanlama", "en" to "Balance & Precision Timing", "es" to "Equilibrio y Sincronización",
            "de" to "Gleichgewicht & Präzises Timing", "fr" to "Équilibre et Timing de Précision", "it" to "Equilibrio e Tempismo di Precisione",
            "pt" to "Equilíbrio e Sincronização", "ru" to "Равновесие и точный тайминг", "ar" to "التوازن والتوقيت الدقيق",
            "zh" to "平衡与精准时机", "ja" to "バランスと精密タイミング", "ko" to "균형과 정밀한 타이밍",
            "hi" to "संतुलन और सटीक समय", "nl" to "Balans en nauwkeurigheid", "pl" to "Równowaga i precyzyjne wyczucie czasu"
        ),
        "game_memory_cards_name" to mapOf(
            "tr" to "Hafıza Kartları", "en" to "Memory Cards", "es" to "Cartas de Memoria",
            "de" to "Gedächtniskarten", "fr" to "Cartes de Mémoire", "it" to "Carte di Memoria",
            "pt" to "Cartas de Memória", "ru" to "Карты памяти", "ar" to "بطاقات الذاكرة",
            "zh" to "记忆卡片", "ja" to "メモリーカード", "ko" to "메모리 카드",
            "hi" to "स्मृति कार्ड", "nl" to "Geheugenkaarten", "pl" to "Karty Pamięci"
        ),
        "game_memory_cards_desc" to mapOf(
            "tr" to "Görsel Hafıza Güçlendirme", "en" to "Visual Memory Boost", "es" to "Potenciador de Memoria Visual",
            "de" to "Visuelles Gedächtnis-Boost", "fr" to "Boost de Mémoire Visuelle", "it" to "Potenziamento della Memoria Visiva",
            "pt" to "Reforço de Memória Visual", "ru" to "Улучшение визуальной памяти", "ar" to "تعزيز الذاكرة البصرية",
            "zh" to "视觉记忆增强", "ja" to "視覚記憶ブースト", "ko" to "시각 기억력 강화",
            "hi" to "दृश्य स्मृति संवर्धन", "nl" to "Visueel geheugen boost", "pl" to "Wzmocnienie pamięci wzrokowej"
        ),
        "game_reaction_name" to mapOf(
            "tr" to "Hızlı Tepki", "en" to "Reaction Test", "es" to "Prueba de Reacción",
            "de" to "Reaktionstest", "fr" to "Test de Réaction", "it" to "Test di Reazione",
            "pt" to "Teste de Reação", "ru" to "Тест на реакцию", "ar" to "اختبار رد الفعل",
            "zh" to "反应测试", "ja" to "反応テスト", "ko" to "반응 테스트",
            "hi" to "प्रतिक्रिया टेस्ट", "nl" to "Reactietest", "pl" to "Test Reakcji"
        ),
        "game_reaction_desc" to mapOf(
            "tr" to "Refleks ve Dikkat Takibi", "en" to "Reflexes & Focus Tracking", "es" to "Reflejos y Enfoque",
            "de" to "Reflexe & Fokus-Tracking", "fr" to "Réflexes et Suivi de Concentration", "it" to "Riflessi e Tracciamento del Focus",
            "pt" to "Reflexos e Foco", "ru" to "Рефлексы и отслеживание фокуса", "ar" to "ردود الفعل وتتبع التركيز",
            "zh" to "反应力与专注追踪", "ja" to "反射神経と集中追跡", "ko" to "반사신경과 집중 추적",
            "hi" to "प्रतिवर्त और फोकस ट्रैकिंग", "nl" to "Reflexen en focus tracking", "pl" to "Odruchy i śledzenie skupienia"
        ),
        "game_number_name" to mapOf(
            "tr" to "Sayı Bulmacası", "en" to "Number Puzzle", "es" to "Rompecabezas de Números",
            "de" to "Zahlenrätsel", "fr" to "Puzzle de Nombres", "it" to "Puzzle di Numeri",
            "pt" to "Quebra-cabeça de Números", "ru" to "Числовая головоломка", "ar" to "لغز الأرقام",
            "zh" to "数字拼图", "ja" to "ナンバーパズル", "ko" to "숫자 퍼즐",
            "hi" to "संख्या पज़ल", "nl" to "Cijferpuzzel", "pl" to "Łamigłówka Liczbowa"
        ),
        "game_number_desc" to mapOf(
            "tr" to "Sayısal Takip ve Hızlı Karar", "en" to "Numerical Tracking & Speed", "es" to "Rastreo Numérico y Velocidad",
            "de" to "Zahlen-Tracking & Geschwindigkeit", "fr" to "Suivi Numérique et Vitesse", "it" to "Tracciamento Numerico e Velocità",
            "pt" to "Rastreamento Numérico e Velocidade", "ru" to "Числовое отслеживание и скорость", "ar" to "التتبع الرقمي والسرعة",
            "zh" to "数字追踪与速度", "ja" to "数字追跡とスピード", "ko" to "숫자 추적과 속도",
            "hi" to "संख्यात्मक ट्रैकिंग और गति", "nl" to "Numeriek volgen en snelheid", "pl" to "Śledzenie liczb i szybkość"
        ),
        "game_quick_sum_name" to mapOf(
            "tr" to "Hızlı Toplama", "en" to "Quick Sum", "es" to "Suma Rápida",
            "de" to "Schnelle Summe", "fr" to "Somme Rapide", "it" to "Somma Rapida",
            "pt" to "Soma Rápida", "ru" to "Быстрая сумма", "ar" to "الجمع السريع",
            "zh" to "快速求和", "ja" to "クイックサム", "ko" to "빠른 덧셈",
            "hi" to "तेज़ जोड़", "nl" to "Snel Optellen", "pl" to "Szybkie Sumowanie"
        ),
        "game_quick_sum_desc" to mapOf(
            "tr" to "Komşu sayıları bağlayıp hedefe ulaş", "en" to "Chain neighbors to reach the target", "es" to "Encadena vecinos para llegar al objetivo",
            "de" to "Verkette Nachbarn bis zum Ziel", "fr" to "Enchaîne les voisins jusqu'à la cible", "it" to "Concatena i vicini fino al bersaglio",
            "pt" to "Encadeie vizinhos até o alvo", "ru" to "Соединяй соседей до цели", "ar" to "اربط المتجاورين للوصول إلى الهدف",
            "zh" to "连接相邻数字达到目标", "ja" to "隣を繋いで目標に到達", "ko" to "이웃을 연결해 목표에 도달",
            "hi" to "लक्ष्य तक पहुँचने के लिए पड़ोसियों को जोड़ें", "nl" to "Koppel buren tot het doel", "pl" to "Łącz sąsiadów, aby osiągnąć cel"
        ),
        "game_missing_name" to mapOf(            "tr" to "Ne Eksik?", "en" to "What Is Missing?", "es" to "¿Qué Falta?",
            "de" to "Was fehlt?", "fr" to "Qu'est-ce qui manque ?", "it" to "Cosa Manca?",
            "pt" to "O Que Falta?", "ru" to "Чего не хватает?", "ar" to "ما المفقود؟",
            "zh" to "缺什么？", "ja" to "何が足りない？", "ko" to "무엇이 빠졌을까?",
            "hi" to "क्या गायब है?", "nl" to "Wat ontbreekt?", "pl" to "Czego brakuje?"
        ),
        "game_missing_desc" to mapOf(
            "tr" to "Görsel Hafıza ve Takip", "en" to "Visual Memory & Tracking", "es" to "Memoria Visual y Rastreo",
            "de" to "Visuelles Gedächtnis & Tracking", "fr" to "Mémoire Visuelle et Suivi", "it" to "Memoria Visiva e Tracciamento",
            "pt" to "Memória Visual e Rastreamento", "ru" to "Визуальная память и отслеживание", "ar" to "الذاكرة البصرية والتتبع",
            "zh" to "视觉记忆与追踪", "ja" to "視覚記憶と追跡", "ko" to "시각 기억과 추적",
            "hi" to "दृश्य स्मृति और ट्रैकिंग", "nl" to "Visueel geheugen en tracking", "pl" to "Pamięć wzrokowa i śledzenie"
        ),
        "game_chess_name" to mapOf(
            "tr" to "Satranç", "en" to "Chess", "es" to "Ajedrez",
            "de" to "Schach", "fr" to "Échecs", "it" to "Scacchi",
            "pt" to "Xadrez", "ru" to "Шахматы", "ar" to "شطرنج",
            "zh" to "国际象棋", "ja" to "チェス", "ko" to "체스",
            "hi" to "शतरंज", "nl" to "Schaken", "pl" to "Szachy"
        ),
        "game_chess_desc" to mapOf(
            "tr" to "Strateji ve İleri Görüş", "en" to "Strategy & Foresight", "es" to "Estrategia y Previsión",
            "de" to "Strategie & Voraussicht", "fr" to "Stratégie et Anticipation", "it" to "Strategia e Previsione",
            "pt" to "Estratégia e Previsão", "ru" to "Стратегия и предвидение", "ar" to "الاستراتيجية والبصيرة",
            "zh" to "策略与远见", "ja" to "戦略と先見", "ko" to "전략과 예지",
            "hi" to "रणनीति और दूरदर्शिता", "nl" to "Strategie en vooruitziendheid", "pl" to "Strategia i przewidywanie"
        ),
        "game_sos_name" to mapOf(
            "tr" to "SOS Oyunu", "en" to "SOS Game", "es" to "Juego SOS",
            "de" to "SOS-Spiel", "fr" to "Jeu SOS", "it" to "Gioco SOS",
            "pt" to "Jogo SOS", "ru" to "Игра SOS", "ar" to "لعبة SOS",
            "zh" to "SOS 游戏", "ja" to "SOSゲーム", "ko" to "SOS 게임",
            "hi" to "SOS खेल", "nl" to "SOS-spel", "pl" to "Gra SOS"
        ),
        "game_sos_desc" to mapOf(
            "tr" to "Örüntü ve Planlama", "en" to "Pattern & Planning", "es" to "Patrón y Planificación",
            "de" to "Muster & Planung", "fr" to "Motif et Planification", "it" to "Schema e Pianificazione",
            "pt" to "Padrão e Planejamento", "ru" to "Узор и планирование", "ar" to "النمط والتخطيط",
            "zh" to "模式与规划", "ja" to "パターンと計画", "ko" to "패턴과 계획",
            "hi" to "पैटर्न और योजना", "nl" to "Patroon en planning", "pl" to "Wzorzec i planowanie"
        ),
        "game_balls_name" to mapOf(
            "tr" to "Top Bulmacası", "en" to "Balls Puzzle", "es" to "Puzle de Bolas",
            "de" to "Kugelrätsel", "fr" to "Puzzle de Balles", "it" to "Puzzle delle Sfere",
            "pt" to "Quebra-cabeça de Bolas", "ru" to "Головоломка с шарами", "ar" to "لغز الكرات",
            "zh" to "球球拼图", "ja" to "ボールパズル", "ko" to "공 퍼즐",
            "hi" to "गेंद पहेली", "nl" to "Ballenpuzzel", "pl" to "Układanka z kulkami"
        ),
        "game_balls_desc" to mapOf(
            "tr" to "Sıralama ve Mantık", "en" to "Sorting & Logic", "es" to "Clasificación y Lógica",
            "de" to "Sortieren & Logik", "fr" to "Tri et Logique", "it" to "Ordinamento e Logica",
            "pt" to "Ordenação e Lógica", "ru" to "Сортировка и логика", "ar" to "الترتيب والمنطق",
            "zh" to "分类与逻辑", "ja" to "仕分けと論理", "ko" to "정렬과 논리",
            "hi" to "छँटाई और तर्क", "nl" to "Sorteren en logica", "pl" to "Sortowanie i logika"
        ),

        "nav_quest" to mapOf(
            "tr" to "GÖREV", "en" to "QUEST", "es" to "MISIONES",
            "de" to "QUEST", "fr" to "QUÊTE", "it" to "MISSIONE",
            "pt" to "MISSÃO", "ru" to "КВЕСТ", "ar" to "مهمة",
            "zh" to "任务", "ja" to "クエスト", "ko" to "퀘스트",
            "hi" to "क्वेस्ट", "nl" to "QUEST", "pl" to "ZADANIE"
        ),
        "nav_incoming" to mapOf(
            "tr" to "GELEN", "en" to "INCOMING", "es" to "ENTRANTE",
            "de" to "EINGANG", "fr" to "ARRIVANT", "it" to "IN ARRIVO",
            "pt" to "CHEGANDO", "ru" to "ВХОДЯЩИЕ", "ar" to "وارد",
            "zh" to "待办", "ja" to "受信", "ko" to "수신",
            "hi" to "आने वाला", "nl" to "INKOMEND", "pl" to "NADCHODZĄCE"
        ),
        "nav_achieve" to mapOf(
            "tr" to "BAŞARIM", "en" to "ACHIEVE", "es" to "LOGROS",
            "de" to "ERFOLGE", "fr" to "SUCCÈS", "it" to "TRAGUARDI",
            "pt" to "CONQUISTAS", "ru" to "ДОСТИЖЕНИЯ", "ar" to "إنجازات",
            "zh" to "成就", "ja" to "実績", "ko" to "업적",
            "hi" to "उपलब्धि", "nl" to "PRESTATIES", "pl" to "OSIĄGNIĘCIA"
        ),
        "nav_notes" to mapOf(
            "tr" to "NOTLAR", "en" to "NOTES", "es" to "NOTAS",
            "de" to "NOTIZEN", "fr" to "NOTES", "it" to "NOTE",
            "pt" to "NOTAS", "ru" to "ЗАМЕТКИ", "ar" to "ملاحظات",
            "zh" to "笔记", "ja" to "ノート", "ko" to "노트",
            "hi" to "नोट्स", "nl" to "NOTITIES", "pl" to "NOTATKI"
        ),
        "offlineMode" to mapOf(
            "tr" to "ÇEVRİMDIŞI MOD", "en" to "OFFLINE MODE", "es" to "MODO SIN CONEXIÓN",
            "de" to "OFFLINE-MODUS", "fr" to "MODE HORS LIGNE", "it" to "MODALITÀ OFFLINE",
            "pt" to "MODO OFFLINE", "ru" to "АВТОНОМНЫЙ РЕЖИМ", "ar" to "وضع عدم الاتصال",
            "zh" to "离线模式", "ja" to "オフラインモード", "ko" to "오프라인 모드",
            "hi" to "ऑफ़लाइन मोड", "nl" to "OFFLINE MODUS", "pl" to "TRYB OFFLINE"
        ),

        "notesBrainDump" to mapOf(
            "tr" to "NOTLAR & ZİHİN DÖKÜMÜ", "en" to "NOTES & BRAIN DUMP", "es" to "NOTAS Y DESCARGA MENTAL",
            "de" to "NOTIZEN & GEDANKENAUSGIESS", "fr" to "NOTES & VIDANGE MENTALE", "it" to "NOTE E BRAIN DUMP",
            "pt" to "NOTAS & DESCARGA MENTAL", "ru" to "ЗАМЕТКИ И ВЫГРУЗКА МЫСЛЕЙ", "ar" to "ملاحظات وتفريغ ذهني",
            "zh" to "笔记与思维导出", "ja" to "ノート＆ブレインダンプ", "ko" to "노트 & 브레인 덤프",
            "hi" to "नोट्स और ब्रेन डंप", "nl" to "NOTITIES & GEDACHTE-DUMP", "pl" to "NOTATKI I ZRZUT MYŚLI"
        ),
        "writeMindPlaceholder" to mapOf(
            "tr" to "Aklına gelen bir şeyi yaz...", "en" to "Write down whatever comes to mind...", "es" to "Escribe lo que tengas en mente...",
            "de" to "Schreib auf, was dir in den Sinn kommt...", "fr" to "Écrivez tout ce qui vous passe par la tête...", "it" to "Scrivi tutto ciò che ti passa per la mente...",
            "pt" to "Escreva o que vier à mente...", "ru" to "Запишите всё, что приходит в голову...", "ar" to "اكتب كل ما يخطر ببالك...",
            "zh" to "写下脑中浮现的任何想法...", "ja" to "頭に浮かんだことを書き留めて...", "ko" to "머리에 떠오르는 것을 적어보세요...",
            "hi" to "जो भी मन में आए लिखें...", "nl" to "Schrijf op wat er in je opkomt...", "pl" to "Zapisz wszystko, co przyjdzie Ci do głowy..."
        ),
        "noNotesYet" to mapOf(
            "tr" to "Henüz kaydedilmiş not/zihin dökümü yok.", "en" to "No notes/brain dump entries saved yet.", "es" to "Aún no hay notas guardadas.",
            "de" to "Noch keine Notizen/Gedankenausgieß gespeichert.", "fr" to "Aucune note/vidange mentale enregistrée.", "it" to "Nessuna nota/brain dump salvato.",
            "pt" to "Ainda não há notas/descarga mental salva.", "ru" to "Нет сохранённых заметок/выгрузок мыслей.", "ar" to "لا توجد ملاحظات محفوظة بعد.",
            "zh" to "暂无保存的笔记/思维导出。", "ja" to "保存されたノート/ブレインダンプはまだありません。", "ko" to "아직 저장된 노트/브레인 덤프가 없습니다.",
            "hi" to "अभी तक कोई नोट/ब्रेन डंप सहेजा नहीं गया है।", "nl" to "Nog geen notities/gedachte-dump opgeslagen.", "pl" to "Brak zapisanych notatek/zrzutów myśli."
        ),
        "dailyChallengeQuest" to mapOf(
            "tr" to "GÜNLÜK CHALLENGE", "en" to "DAILY CHALLENGE", "es" to "DESAFÍO DIARIO",
            "de" to "TÄGLICHE HERAUSFORDERUNG", "fr" to "DÉFI QUOTIDIEN", "it" to "SFIDA GIORNALIERA",
            "pt" to "DESAFIO DIÁRIO", "ru" to "ЕЖЕДНЕВНЫЙ ВЫЗОВ", "ar" to "تحدٍّ يومي",
            "zh" to "每日挑战", "ja" to "デイリーチャレンジ", "ko" to "일일 챌린지",
            "hi" to "दैनिक चुनौती", "nl" to "DAGELIJKSE UITDAGING", "pl" to "CODZIENNE WYZWANIE"
        ),
        "focus30Min" to mapOf(
            "tr" to "30 Dakika Odaklan", "en" to "Focus for 30 Minutes", "es" to "Enfócate por 30 Minutos",
            "de" to "30 Minuten fokussieren", "fr" to "Concentration de 30 minutes", "it" to "Concentrati per 30 minuti",
            "pt" to "Concentre-se por 30 minutos", "ru" to "30 минут фокуса", "ar" to "ركّز لمدة 30 دقيقة",
            "zh" to "专注30分钟", "ja" to "30分間集中", "ko" to "30분 집중",
            "hi" to "30 मिनट फोकस करें", "nl" to "30 minuten focussen", "pl" to "Skup się przez 30 minut"
        ),
        "completedBadge" to mapOf(
            "tr" to "✅ TAMAMLANDI", "en" to "✅ COMPLETED", "es" to "✅ COMPLETADO",
            "de" to "✅ ABGESCHLOSSEN", "fr" to "✅ TERMINÉ", "it" to "✅ COMPLETATO",
            "pt" to "✅ CONCLUÍDO", "ru" to "✅ ВЫПОЛНЕНО", "ar" to "✅ مكتمل",
            "zh" to "✅ 已完成", "ja" to "✅ 完了", "ko" to "✅ 완료",
            "hi" to "✅ पूर्ण", "nl" to "✅ VOLTOOID", "pl" to "✅ UKOŃCZONE"
        ),
        "achievements" to mapOf(
            "tr" to "BAŞARIMLAR", "en" to "ACHIEVEMENTS", "es" to "LOGROS",
            "de" to "ERFOLGE", "fr" to "SUCCÈS", "it" to "TRAGUARDI",
            "pt" to "CONQUISTAS", "ru" to "ДОСТИЖЕНИЯ", "ar" to "إنجازات",
            "zh" to "成就", "ja" to "実績", "ko" to "업적",
            "hi" to "उपलब्धियाँ", "nl" to "PRESTATIES", "pl" to "OSIĄGNIĘCIA"
        ),
        "achFirstStep" to mapOf(
            "tr" to "İlk Adım", "en" to "First Step", "es" to "Primer Paso",
            "de" to "Erster Schritt", "fr" to "Premier Pas", "it" to "Primo Passo",
            "pt" to "Primeiro Passo", "ru" to "Первый шаг", "ar" to "الخطوة الأولى",
            "zh" to "第一步", "ja" to "ファーストステップ", "ko" to "첫 걸음",
            "hi" to "पहला कदम", "nl" to "Eerste Stap", "pl" to "Pierwszy Krok"
        ),
        "achFirstStepDesc" to mapOf(
            "tr" to "Uygulamaya giriş yap ve ilk seansını başlat.", "en" to "Log in to the app and start your first session.", "es" to "Inicia sesión y comienza tu primera sesión.",
            "de" to "Melde dich an und starte deine erste Sitzung.", "fr" to "Connectez-vous et démarrez votre première session.", "it" to "Accedi e avvia la tua prima sessione.",
            "pt" to "Entre e inicie sua primeira sessão.", "ru" to "Войдите и начните свою первую сессию.", "ar" to "سجّل الدخول وابدأ جلستك الأولى.",
            "zh" to "登录应用并开始你的第一次会话。", "ja" to "ログインして最初のセッションを開始。", "ko" to "로그인하고 첫 세션을 시작하세요.",
            "hi" to "लॉगिन करें और अपना पहला सत्र शुरू करें।", "nl" to "Log in en start je eerste sessie.", "pl" to "Zaloguj się i rozpocznij pierwszą sesję."
        ),
        "achCoinHunter" to mapOf(
            "tr" to "Para Avcısı", "en" to "Coin Hunter", "es" to "Cazador de Monedas",
            "de" to "Münzenjäger", "fr" to "Chasseur de Pièces", "it" to "Cacciatore di Monete",
            "pt" to "Caçador de Moedas", "ru" to "Охотник за монетами", "ar" to "صياد العملات",
            "zh" to "硬币猎人", "ja" to "コインハンター", "ko" to "코인 헌터",
            "hi" to "कॉइन हंटर", "nl" to "Muntenjager", "pl" to "Łowca Monet"
        ),
        "achCoinHunterDesc" to mapOf(
            "tr" to "Toplamda 100 altına ulaş.", "en" to "Reach 100 total coins.", "es" to "Alcanza 100 monedas totales.",
            "de" to "Erreiche insgesamt 100 Münzen.", "fr" to "Atteignez 100 pièces au total.", "it" to "Raggiungi 100 monete totali.",
            "pt" to "Alcance 100 moedas no total.", "ru" to "Накопите 100 монет.", "ar" to "اجمع 100 عملة إجمالاً.",
            "zh" to "累计获得100枚硬币。", "ja" to "合計100コインに到達。", "ko" to "총 100 코인 달성.",
            "hi" to "कुल 100 कॉइन तक पहुँचें।", "nl" to "Verzamel in totaal 100 munten.", "pl" to "Zbierz łącznie 100 monet."
        ),
        "achExpHacker" to mapOf(
            "tr" to "Deneyimli Hacker", "en" to "Experienced Hacker", "es" to "Hacker Experimentado",
            "de" to "Erfahrener Hacker", "fr" to "Hacker Expérimenté", "it" to "Hacker Esperto",
            "pt" to "Hacker Experiente", "ru" to "Опытный хакер", "ar" to "هاكر محترف",
            "zh" to "资深黑客", "ja" to "経験豊富なハッカー", "ko" to "숙련된 해커",
            "hi" to "अनुभवी हैकर", "nl" to "Ervaren Hacker", "pl" to "Doświadczony Haker"
        ),
        "achExpHackerDesc" to mapOf(
            "tr" to "500 Şirket Puanına ulaş.", "en" to "Reach 500 Company Points.", "es" to "Alcanza 500 Puntos de Empresa.",
            "de" to "Erreiche 500 Firmenpunkte.", "fr" to "Atteignez 500 points d'entreprise.", "it" to "Raggiungi 500 punti aziendali.",
            "pt" to "Alcance 500 Pontos de Empresa.", "ru" to "Наберите 500 очков компании.", "ar" to "حقق 500 نقطة شركة.",
            "zh" to "达到500公司积分。", "ja" to "500カンパニーポイントに到達。", "ko" to "500 회사 포인트 달성.",
            "hi" to "500 कंपनी पॉइंट तक पहुँचें।", "nl" to "Bereik 500 bedrijfspunten.", "pl" to "Osiągnij 500 punktów firmy."
        ),
        "achSysAdmin" to mapOf(
            "tr" to "Sistem Yetkilisi", "en" to "System Admin", "es" to "Administrador del Sistema",
            "de" to "Systemadministrator", "fr" to "Administrateur Système", "it" to "Amministratore di Sistema",
            "pt" to "Administrador do Sistema", "ru" to "Системный администратор", "ar" to "مسؤول النظام",
            "zh" to "系统管理员", "ja" to "システム管理者", "ko" to "시스템 관리자",
            "hi" to "सिस्टम व्यवस्थापक", "nl" to "Systeembeheerder", "pl" to "Administrator Systemu"
        ),
        "achSysAdminDesc" to mapOf(
            "tr" to "Kurucu Ortak rütbesine yüksel.", "en" to "Reach Co-Founder rank.", "es" to "Alcanza el rango de Cofundador.",
            "de" to "Erreiche den Rang Mitgründer.", "fr" to "Atteignez le rang de Cofondateur.", "it" to "Raggiungi il rango di Co-Fondatore.",
            "pt" to "Alcance o rank de Cofundador.", "ru" to "Достигните звания Сооснователя.", "ar" to "حقق رتبة المؤسس المشارك.",
            "zh" to "达到联合创始人等级。", "ja" to "共同創業者ランクに到達。", "ko" to "공동 창립자 랭크 달성.",
            "hi" to "सह-संस्थापक रैंक तक पहुँचें।", "nl" to "Bereik de rang Mede-oprichter.", "pl" to "Osiągnij rangę Współzałożyciela."
        ),
        "unlockedTag" to mapOf(
            "tr" to "KİLİT AÇILDI ✅", "en" to "UNLOCKED ✅", "es" to "DESBLOQUEADO ✅",
            "de" to "ENTSPERRT ✅", "fr" to "DÉVERROILLÉ ✅", "it" to "SBLOCCATO ✅",
            "pt" to "DESBLOQUEADO ✅", "ru" to "ОТКРЫТО ✅", "ar" to "تم الفتح ✅",
            "zh" to "已解锁 ✅", "ja" to "アンロック済み ✅", "ko" to "잠금 해제됨 ✅",
            "hi" to "अनलॉक किया गया ✅", "nl" to "ONTGRENDELD ✅", "pl" to "ODBLOKOWANE ✅"
        ),
        "lockedTag" to mapOf(
            "tr" to "KİLİTLİ 🔒", "en" to "LOCKED 🔒", "es" to "BLOQUEADO 🔒",
            "de" to "GESPERRT 🔒", "fr" to "VERROUILLÉ 🔒", "it" to "BLOCCATO 🔒",
            "pt" to "BLOQUEADO 🔒", "ru" to "ЗАКРЫТО 🔒", "ar" to "مقفل 🔒",
            "zh" to "已锁定 🔒", "ja" to "ロック中 🔒", "ko" to "잠김 🔒",
            "hi" to "लॉक किया गया 🔒", "nl" to "VERGRENDELD 🔒", "pl" to "ZABLOKOWANE 🔒"
        ),
        "incomingTasks" to mapOf(
            "tr" to "GELEN GÖREVLER", "en" to "INCOMING TASKS", "es" to "TAREAS ENTRANTES",
            "de" to "EINGEHENDE AUFGABEN", "fr" to "TÂCHES ENTRANTES", "it" to "ATTIVITÀ IN ARRIVO",
            "pt" to "TAREFAS CHEGANDO", "ru" to "ВХОДЯЩИЕ ЗАДАЧИ", "ar" to "المهام الواردة",
            "zh" to "待办任务", "ja" to "受信タスク", "ko" to "수신 작업",
            "hi" to "आने वाले कार्य", "nl" to "INKOMENDE TAKEN", "pl" to "NADCHODZĄCE ZADANIA"
        ),
        "noPendingTasks" to mapOf(
            "tr" to "Şu an bekleyen görev yok.", "en" to "No pending tasks right now.", "es" to "No hay tareas pendientes en este momento.",
            "de" to "Derzeit keine ausstehenden Aufgaben.", "fr" to "Aucune tâche en attente pour le moment.", "it" to "Nessuna attività in attesa al momento.",
            "pt" to "Nenhuma tarefa pendente no momento.", "ru" to "Нет ожидающих задач.", "ar" to "لا توجد مهام معلقة حالياً.",
            "zh" to "暂无待处理任务。", "ja" to "現在保留中のタスクはありません。", "ko" to "현재 대기 중인 작업이 없습니다.",
            "hi" to "अभी कोई लंबित कार्य नहीं है।", "nl" to "Geen taken in afwachting.", "pl" to "Brak oczekujących zadań."
        ),
        "senderLabel" to mapOf(
            "tr" to "GÖNDEREN", "en" to "SENDER", "es" to "REMITENTE",
            "de" to "ABSENDER", "fr" to "EXPÉDITEUR", "it" to "MITTENTE",
            "pt" to "REMETENTE", "ru" to "ОТПРАВИТЕЛЬ", "ar" to "المرسل",
            "zh" to "发送者", "ja" to "送信者", "ko" to "보낸 사람",
            "hi" to "भेजने वाला", "nl" to "AFZENDER", "pl" to "NADAWCA"
        ),
        "fromFriend" to mapOf(
            "tr" to "Arkadaştan", "en" to "From Friend", "es" to "De Amigo",
            "de" to "Von Freund", "fr" to "D'Ami", "it" to "Da Amico",
            "pt" to "De Amigo", "ru" to "От друга", "ar" to "من صديق",
            "zh" to "来自好友", "ja" to "友達から", "ko" to "친구로부터",
            "hi" to "दोस्त से", "nl" to "Van Vriend", "pl" to "Od Przyjaciela"
        ),
        "friendCat" to mapOf(
            "tr" to "Arkadaş", "en" to "Friend", "es" to "Amigo",
            "de" to "Freund", "fr" to "Ami", "it" to "Amico",
            "pt" to "Amigo", "ru" to "Друг", "ar" to "صديق",
            "zh" to "好友", "ja" to "友達", "ko" to "친구",
            "hi" to "दोस्त", "nl" to "Vriend", "pl" to "Przyjaciel"
        ),
        "acceptBtn" to mapOf(
            "tr" to "Kabul Et", "en" to "Accept", "es" to "Aceptar",
            "de" to "Annehmen", "fr" to "Accepter", "it" to "Accetta",
            "pt" to "Aceitar", "ru" to "Принять", "ar" to "قبول",
            "zh" to "接受", "ja" to "受け入れる", "ko" to "수락",
            "hi" to "स्वीकार करें", "nl" to "Accepteren", "pl" to "Akceptuj"
        ),
        "taskAccepted" to mapOf(
            "tr" to "Görev kabul edildi!", "en" to "Task accepted!", "es" to "¡Tarea aceptada!",
            "de" to "Aufgabe akzeptiert!", "fr" to "Tâche acceptée !", "it" to "Attività accettata!",
            "pt" to "Tarefa aceita!", "ru" to "Задача принята!", "ar" to "تم قبول المهمة!",
            "zh" to "任务已接受！", "ja" to "タスクを受け取りました！", "ko" to "작업이 수락되었습니다!",
            "hi" to "कार्य स्वीकृत!", "nl" to "Taak geaccepteerd!", "pl" to "Zadanie zaakceptowane!"
        ),
        "dailyRewardTitle" to mapOf(
            "tr" to "🎁 Günlük Ödül!", "en" to "🎁 Daily Reward!", "es" to "🎁 Recompensa Diaria!",
            "de" to "🎁 Tägliche Belohnung!", "fr" to "🎁 Récompense Quotidienne !", "it" to "🎁 Ricompensa Giornaliera!",
            "pt" to "🎁 Recompensa Diária!", "ru" to "🎁 Ежедневная награда!", "ar" to "🎁 مكافأة يومية!",
            "zh" to "🎁 每日奖励！", "ja" to "🎁 デイリーリワード！", "ko" to "🎁 일일 보상!",
            "hi" to "🎁 दैनिक इनाम!", "nl" to "🎁 Dagelijkse Beloning!", "pl" to "🎁 Codzienna Nagroda!"
        ),
        "claimReward" to mapOf(
            "tr" to "Ödülü Al", "en" to "Claim Reward", "es" to "Reclamar Recompensa",
            "de" to "Belohnung Einlösen", "fr" to "Réclamer Récompense", "it" to "Riscatta Ricompensa",
            "pt" to "Resgatar Recompensa", "ru" to "Забрать награду", "ar" to "استلام المكافأة",
            "zh" to "领取奖励", "ja" to "報酬を受け取る", "ko" to "보상 받기",
            "hi" to "इनाम प्राप्त करें", "nl" to "Beloning Opeisen", "pl" to "Odbierz Nagrodę"
        ),
        "rewardClaimed" to mapOf(
            "tr" to "Ödül alındı! (+20 Altın)", "en" to "Reward claimed! (+20 Coins)", "es" to "¡Recompensa reclamada! (+20 Monedas)",
            "de" to "Belohnung eingelöst! (+20 Münzen)", "fr" to "Récompense réclamée ! (+20 Pièces)", "it" to "Ricompensa riscattata! (+20 Monete)",
            "pt" to "Recompensa resgatada! (+20 Moedas)", "ru" to "Награда получена! (+20 монет)", "ar" to "تم استلام المكافأة! (+20 عملة)",
            "zh" to "奖励已领取！(+20 硬币)", "ja" to "報酬を受け取りました！(+20コイン)", "ko" to "보상 수령 완료! (+20 코인)",
            "hi" to "इनाम प्राप्त हुआ! (+20 कॉइन)", "nl" to "Beloning opgeëist! (+20 Munten)", "pl" to "Nagroda odebrana! (+20 Monet)"
        ),

        "yimeCenter" to mapOf(
            "tr" to "YİME CENTER", "en" to "YİME CENTER", "es" to "YİME CENTER",
            "de" to "YİME CENTER", "fr" to "YİME CENTER", "it" to "YİME CENTER",
            "pt" to "YİME CENTER", "ru" to "YİME CENTER", "ar" to "مركز ييمي",
            "zh" to "YIME中心", "ja" to "YIMEセンター", "ko" to "YIME 센터",
            "hi" to "YIME सेंटर", "nl" to "YIME CENTRUM", "pl" to "YIME CENTER"
        ),
        "officeLayouts" to mapOf(
            "tr" to "Ofis Düzenleri", "en" to "Office Layouts", "es" to "Diseños de Oficina",
            "de" to "Bürolayouts", "fr" to "Aménagements de Bureau", "it" to "Layout Ufficio",
            "pt" to "Layouts de Escritório", "ru" to "Расположения офиса", "ar" to "تصاميم المكتب",
            "zh" to "办公室布局", "ja" to "オフィスレイアウト", "ko" to "오피스 레이아웃",
            "hi" to "ऑफिस लेआउट", "nl" to "Kantoorindelingen", "pl" to "Układ Biura"
        ),
        "softwareOffice" to mapOf(
            "tr" to "Yazılım Ofisi", "en" to "Software Office", "es" to "Oficina de Software",
            "de" to "Softwarebüro", "fr" to "Bureau Logiciel", "it" to "Ufficio Software",
            "pt" to "Escritório de Software", "ru" to "Офис разработки", "ar" to "مكتب البرمجيات",
            "zh" to "软件办公室", "ja" to "ソフトウェアオフィス", "ko" to "소프트웨어 오피스",
            "hi" to "सॉफ्टवेयर ऑफिस", "nl" to "Softwarekantoor", "pl" to "Biuro Oprogramowania"
        ),
        "designOffice" to mapOf(
            "tr" to "Tasarım Ofisi", "en" to "Design Office", "es" to "Oficina de Diseño",
            "de" to "Designbüro", "fr" to "Bureau Design", "it" to "Ufficio Design",
            "pt" to "Escritório de Design", "ru" to "Офис дизайна", "ar" to "مكتب التصميم",
            "zh" to "设计办公室", "ja" to "デザインオフィス", "ko" to "디자인 오피스",
            "hi" to "डिज़ाइन ऑफिस", "nl" to "Ontwerpkantoor", "pl" to "Biuro Projektowe"
        ),
        "gamingOffice" to mapOf(
            "tr" to "Gaming Ofisi", "en" to "Gaming Office", "es" to "Oficina de Gaming",
            "de" to "Gaming-Büro", "fr" to "Bureau Gaming", "it" to "Ufficio Gaming",
            "pt" to "Escritório de Gaming", "ru" to "Игровой офис", "ar" to "مكتب الألعاب",
            "zh" to "游戏办公室", "ja" to "ゲーミングオフィス", "ko" to "게이밍 오피스",
            "hi" to "गेमिंग ऑफिस", "nl" to "Gamingkantoor", "pl" to "Biuro Gamingowe"
        ),
        "ceoOffice" to mapOf(
            "tr" to "CEO Ofisi", "en" to "CEO Office", "es" to "Oficina de CEO",
            "de" to "CEO-Büro", "fr" to "Bureau CEO", "it" to "Ufficio CEO",
            "pt" to "Escritório de CEO", "ru" to "Офис CEO", "ar" to "مكتب المدير التنفيذي",
            "zh" to "CEO办公室", "ja" to "CEOオフィス", "ko" to "CEO 오피스",
            "hi" to "CEO ऑफिस", "nl" to "CEO-kantoor", "pl" to "Biuro CEO"
        ),
        "loadBtn" to mapOf(
            "tr" to "YÜKLE", "en" to "LOAD", "es" to "CARGAR",
            "de" to "LADEN", "fr" to "CHARGER", "it" to "CARICA",
            "pt" to "CARREGAR", "ru" to "ЗАГРУЗИТЬ", "ar" to "تحميل",
            "zh" to "加载", "ja" to "読み込み", "ko" to "불러오기",
            "hi" to "लोड करें", "nl" to "LADEN", "pl" to "ZAŁADUJ"
        ),
        "saveBtnShort" to mapOf(
            "tr" to "KAYDET", "en" to "SAVE", "es" to "GUARDAR",
            "de" to "SPEICHERN", "fr" to "ENREGISTRER", "it" to "SALVA",
            "pt" to "SALVAR", "ru" to "СОХРАНИТЬ", "ar" to "حفظ",
            "zh" to "保存", "ja" to "保存", "ko" to "저장",
            "hi" to "सहेजें", "nl" to "OPSLAAN", "pl" to "ZAPISZ"
        ),
        "meetingCenter" to mapOf(
            "tr" to "MEETING CENTER", "en" to "MEETING CENTER", "es" to "CENTRO DE REUNIONES",
            "de" to "MEETING-CENTER", "fr" to "CENTRE DE RÉUNION", "it" to "CENTRO RIUNIONI",
            "pt" to "CENTRO DE REUNIÕES", "ru" to "ЦЕНТР ВСТРЕЧ", "ar" to "مركز الاجتماعات",
            "zh" to "会议中心", "ja" to "ミーティングセンター", "ko" to "미팅 센터",
            "hi" to "मीटिंग सेंटर", "nl" to "VERGADERCENTRUM", "pl" to "CENTRUM SPOTKAŃ"
        ),
        "costLabel" to mapOf(
            "tr" to "Maliyet", "en" to "Cost", "es" to "Costo",
            "de" to "Kosten", "fr" to "Coût", "it" to "Costo",
            "pt" to "Custo", "ru" to "Стоимость", "ar" to "التكلفة",
            "zh" to "费用", "ja" to "コスト", "ko" to "비용",
            "hi" to "लागत", "nl" to "Kosten", "pl" to "Koszt"
        ),
        "neonFocus" to mapOf(
            "tr" to "ODAK", "en" to "FOCUS", "es" to "ENFOQUE",
            "de" to "FOKUS", "fr" to "FOCUS", "it" to "FOCUS",
            "pt" to "FOCO", "ru" to "ФОКУС", "ar" to "تركيز",
            "zh" to "专注", "ja" to "フォーカス", "ko" to "포커스",
            "hi" to "फोकस", "nl" to "FOCUS", "pl" to "FOKUS"
        ),
        "neonXpBoost" to mapOf(
            "tr" to "+5% XP BONUSU", "en" to "+5% XP BOOST", "es" to "+5% IMPULSO XP",
            "de" to "+5% XP-BOOST", "fr" to "+5% BOOST XP", "it" to "+5% BOOST XP",
            "pt" to "+5% IMPULSO XP", "ru" to "+5% БОНУС XP", "ar" to "+5% تعزيز XP",
            "zh" to "+5% 经验加成", "ja" to "+5% XPブースト", "ko" to "+5% XP 부스트",
            "hi" to "+5% XP बूस्ट", "nl" to "+5% XP-BOOST", "pl" to "+5% BOOST XP"
        ),
        "coinsLabel" to mapOf(
            "tr" to "Coin", "en" to "Coins", "es" to "Monedas",
            "de" to "Münzen", "fr" to "Pièces", "it" to "Monete",
            "pt" to "Moedas", "ru" to "Монеты", "ar" to "عملات",
            "zh" to "金币", "ja" to "コイン", "ko" to "코인",
            "hi" to "कॉइन", "nl" to "Munten", "pl" to "Monety"
        ),
        "lvlShort" to mapOf(
            "tr" to "SVL", "en" to "LVL", "es" to "NIV",
            "de" to "LVL", "fr" to "NIV", "it" to "LIV",
            "pt" to "NÍV", "ru" to "УР", "ar" to "مستوى",
            "zh" to "等级", "ja" to "Lv", "ko" to "레벨",
            "hi" to "लेव", "nl" to "LVL", "pl" to "POZ"
        ),
        "quoteAtaturk" to mapOf(
            "tr" to "Zafer, zafer benimdir diyebilenindir. Başarı ise başaracağım diyerek başlayarak sonunda başardım diyenindir. - Mustafa Kemal Atatürk", "en" to "Victory belongs to those who can say victory is mine. Success belongs to those who start by saying I will succeed and end by saying I have succeeded. - Mustafa Kemal Ataturk", "es" to "La victoria es de quien puede decir la victoria es mía. El éxito es de quien empieza diciendo lo lograré y termina diciendo lo logré. - Mustafa Kemal Ataturk",
            "de" to "Der Sieg gehört dem, der sagen kann: Der Sieg ist mein. Der Erfolg gehört dem, der mit Ich werde es schaffen beginnt und mit Ich habe es geschafft endet. - Mustafa Kemal Atatürk", "fr" to "La victoire appartient à celui qui peut dire la victoire est mienne. Le succès appartient à celui qui commence par dire je réussirai et finit par dire j'ai réussi. - Mustafa Kemal Ataturk", "it" to "La vittoria appartiene a chi può dire la vittoria è mia. Il successo appartiene a chi inizia dicendo ce la farò e finisce dicendo ce l'ho fatta. - Mustafa Kemal Ataturk",
            "pt" to "A vitória pertence a quem pode dizer a vitória é minha. O sucesso pertence a quem começa dizendo eu vou conseguir e termina dizendo eu consegui. - Mustafa Kemal Ataturk", "ru" to "Победа принадлежит тому, кто может сказать победа моя. Успех принадлежит тому, кто начинает с я добьюсь и заканчивает я добился. - Мустафа Кемаль Ататюрк", "ar" to "النصر لمن يقول النصر لي. والنجاح لمن يبدأ بقول سأنجح وينتهي بقول لقد نجحت. - مصطفى كمال أتاتورك",
            "zh" to "胜利属于能说胜利属于我的人。成功属于以我会成功开始，以我成功了结束的人。 - 穆斯塔法·凯末尔·阿塔图尔克", "ja" to "勝利は勝利は我にありと言える者のものだ。成功は成功すると言い始め、成功したと言い終わる者のものだ。- ムスタファ・ケマル・アタテュルク", "ko" to "승리는 승리는 내 것이라 말할 수 있는 자의 것이다. 성공은 성공하겠다라 시작해 성공했다라 끝내는 자의 것이다. - 무스타파 케말 아타튀르크",
            "hi" to "विजय उसकी है जो कह सके विजय मेरी है। सफलता उसकी है जो मैं सफल होऊंगा कहकर शुरू करे और मैं सफल हो गया कहकर समाप्त करे। - मुस्तफा कमाल अतातुर्क", "nl" to "De overwinning is voor wie kan zeggen: de overwinning is van mij. Het succes is voor wie begint met ik zal slagen en eindigt met ik heb geslagen. - Mustafa Kemal Ataturk", "pl" to "Zwyciestwo nalezy do tego, kto moze powiedziec: zwyciestwo jest moje. Sukces nalezy do tego, kto zaczyna od osiagnie sukces i konczy osiagnalem sukces. - Mustafa Kemal Ataturk"
        ),
        "quote1" to mapOf(
            "tr" to "Disiplin, hedefler ile başarı arasındaki köprüdür. — Jim Rohn", "en" to "Discipline is the bridge between goals and accomplishment. — Jim Rohn", "es" to "La disciplina es el puente entre las metas y los logros. — Jim Rohn",
            "de" to "Disziplin ist die Brücke zwischen Zielen und Erfolg. — Jim Rohn", "fr" to "La discipline est le pont entre les objectifs et l'accomplissement. — Jim Rohn", "it" to "La disciplina è il ponte tra gli obiettivi e il successo. — Jim Rohn",
            "pt" to "A disciplina é a ponte entre metas e realizações. — Jim Rohn", "ru" to "Дисциплина — мост между целями и достижениями. — Джим Рон", "ar" to "الانضباط هو الجسر بين الأهداف والإنجاز. — جيم رون",
            "zh" to "自律是目标与成就之间的桥梁。— 吉姆·罗恩", "ja" to "規律は目標と達成の架け橋。— ジム・ローン", "ko" to "훈련은 목표와 성취를 잇는 다리이다. — 짐 로운",
            "hi" to "अनुशासन लक्ष्यों और उपलब्धियों के बीच का पुल है। — जिम रोन", "nl" to "Discipline is de brug tussen doelen en prestaties. — Jim Rohn", "pl" to "Dyscyplina to most między celami a osiągnięciami. — Jim Rohn"
        ),
        "quote2" to mapOf(
            "tr" to "Meşgul olmak yerine üretken olmaya odaklan. — Tim Ferriss", "en" to "Focus on being productive instead of busy. — Tim Ferriss", "es" to "Enfócate en ser productivo en lugar de estar ocupado. — Tim Ferriss",
            "de" to "Konzentriere dich auf Produktivität statt auf Beschäftigung. — Tim Ferriss", "fr" to "Concentrez-vous sur la productivité plutôt que sur l'occupation. — Tim Ferriss", "it" to "Concentrati sulla produttività invece che sull'essere occupato. — Tim Ferriss",
            "pt" to "Concentre-se em ser produtivo em vez de ocupado. — Tim Ferriss", "ru" to "Фокусируйся на продуктивности, а не на занятости. — Тим Феррис", "ar" to "ركّز على الإنتاجية بدلاً من الانشغال. — تيم فيريس",
            "zh" to "专注于高效而非忙碌。— 蒂姆·费里斯", "ja" to "忙しくではなく、生産的に集中しよう。— ティム・フェリス", "ko" to "바쁜 것보다 생산적으로 집중하라. — 팀 페리스",
            "hi" to "व्यस्त होने के बजाय उत्पादक होने पर ध्यान दें। — टिम फेरिस", "nl" to "Focus op productiviteit in plaats van drukte. — Tim Ferriss", "pl" to "Skup się na produktywności, a nie na zajętości. — Tim Ferriss"
        ),
        "quote3" to mapOf(
            "tr" to "Zihniniz fikir üretmek içindir, onları saklamak için değil. — David Allen", "en" to "Your mind is for having ideas, not holding them. — David Allen", "es" to "Tu mente es para tener ideas, no para guardarlas. — David Allen",
            "de" to "Dein Geist ist dazu da, Ideen zu haben, nicht sie zu speichern. — David Allen", "fr" to "Votre esprit sert à avoir des idées, pas à les garder. — David Allen", "it" to "La tua mente serve per avere idee, non per conservarle. — David Allen",
            "pt" to "Sua mente é para ter ideias, não para guardá-las. — David Allen", "ru" to "Твой разум для идей, а не для их хранения. — Дэвид Аллен", "ar" to "عقلك لصنع الأفكار، لا لحفظها. — ديفيد ألن",
            "zh" to "你的大脑是用来产生想法的，不是用来储存它们的。— 戴维·艾伦", "ja" to "頭はアイデアを生むためのもので、保管するためのものではない。— デビッド・アレン", "ko" to "당신의 마음은 아이디어를 갖기 위한 것이지, 담아두기 위한 것이 아니다. — 데이비드 앨런",
            "hi" to "आपका दिमाग विचार रखने के लिए नहीं, उत्पन्न करने के लिए है। — डेविड एलन", "nl" to "Je geest is om ideeën te hebben, niet om ze vast te houden. — David Allen", "pl" to "Twój umysł służy do tworzenia pomysłów, nie do ich przechowywania. — David Allen"
        ),
        "quote4" to mapOf(
            "tr" to "Öne geçmenin sırrı başlamaktır. — Mark Twain", "en" to "The secret of getting ahead is getting started. — Mark Twain", "es" to "El secreto para salir adelante es empezar. — Mark Twain",
            "de" to "Das Geheimnis des Vorankommens ist der Anfang. — Mark Twain", "fr" to "Le secret pour avancer est de commencer. — Mark Twain", "it" to "Il segreto per andare avanti è iniziare. — Mark Twain",
            "pt" to "O segredo para se adiantar é começar. — Mark Twain", "ru" to "Секрет продвижения — начать. — Марк Твен", "ar" to "سرّ التقدم هو البدء. — مارك توين",
            "zh" to "领先的秘诀就是开始。— 马克·吐温", "ja" to "前に進む秘訣は始めることだ。— マーク・トウェイン", "ko" to "앞서 나가는 비결은 시작하는 것이다. — 마크 트웨인",
            "hi" to "आगे बढ़ने का राज शुरू करना है। — मार्क ट्वेन", "nl" to "Het geheim van vooruitkomen is beginnen. — Mark Twain", "pl" to "Sekret wyprzedzania to zaczęcie. — Mark Twain"
        ),
        "quote5" to mapOf(
            "tr" to "Küçük ilerleme de bir ilerlemedir. — Anonim", "en" to "Small progress is still progress. — Anonymous", "es" to "Un pequeño progreso sigue siendo progreso. — Anónimo",
            "de" to "Kleiner Fortschritt ist immer noch Fortschritt. — Anonym", "fr" to "Un petit progrès reste un progrès. — Anonyme", "it" to "Un piccolo progresso è comunque un progresso. — Anonimo",
            "pt" to "Um pequeno progresso ainda é progresso. — Anônimo", "ru" to "Небольшой прогресс — тоже прогресс. — Аноним", "ar" to "التقدم البسيط لا يزال تقدماً. — مجهول",
            "zh" to "微小的进步也是进步。— 无名", "ja" to "小さな進歩も進歩だ。— 匿名", "ko" to "작은 진전도 진전이다. — 익명",
            "hi" to "छोटी प्रगति भी प्रगति है। — अनाम", "nl" to "Kleine vooruitgang is nog steeds vooruitgang. — Anoniem", "pl" to "Mały postęp to wciąż postęp. — Anonim"
        ),
        "quote6" to mapOf(
            "tr" to "İnanmak başarmanın yarısıdır. — Theodore Roosevelt", "en" to "Believing is half the battle. — Theodore Roosevelt", "es" to "Creer es la mitad de la batalla. — Theodore Roosevelt",
            "de" to "Glauben ist die halbe Miete. — Theodore Roosevelt", "fr" to "Croire est la moitié de la bataille. — Theodore Roosevelt", "it" to "Credere è metà della battaglia. — Theodore Roosevelt",
            "pt" to "Acreditar é metade da batalha. — Theodore Roosevelt", "ru" to "Вера — половина битвы. — Теодор Рузвельт", "ar" to "الإيمان نصف المعركة. — ثيودور روزفلت",
            "zh" to "信念是战斗的一半。— 西奥多·罗斯福", "ja" to "信じることは戦いの半分だ。— セオドア・ルーズベルト", "ko" to "믿는 것은 싸움의 절반이다. — 시어도어 루스벨트",
            "hi" to "विश्वास लड़ाई का आधा हिस्सा है। — थियोडोर रूजवेल्ट", "nl" to "Geloven is de halve strijd. — Theodore Roosevelt", "pl" to "Wiara to połowa bitwy. — Theodore Roosevelt"
        ),
        "quote7" to mapOf(
            "tr" to "Disiplin, nefret ettiğin şeyi yapmak ama onu seviyormuş gibi yapmaktır. — Mike Tyson", "en" to "Discipline is doing what you hate to do, but doing it like you love it. — Mike Tyson", "es" to "La disciplina es hacer lo que odias, pero hacerlo como si te encantara. — Mike Tyson",
            "de" to "Disziplin ist, das zu tun, was man hasst, aber so zu tun, als liebe man es. — Mike Tyson", "fr" to "La discipline, c'est faire ce qu'on déteste, mais le faire comme si on l'aimait. — Mike Tyson", "it" to "La disciplina è fare ciò che odi, ma farlo come se lo amassi. — Mike Tyson",
            "pt" to "Disciplina é fazer o que odeias, mas fazê-lo como se amasses. — Mike Tyson", "ru" to "Дисциплина — делать то, что ненавидишь, но делать так, будто любишь. — Майк Тайсон", "ar" to "الانضباط هو فعل ما تكره، لكن بفعله وكأنك تحبه. — مايك تايسون",
            "zh" to "自律就是做你讨厌的事，但像热爱它一样去做。— 迈克·泰森", "ja" to "規律とは嫌いなことをすることだが、好きなようにやることだ。— マイク・タイソン", "ko" to "훈련이란 싫어하는 일을 하되, 좋아하는 것처럼 하는 것이다. — 마이크 타이슨",
            "hi" to "अनुशासन वह करना है जो आपको नापसंद है, लेकिन उसे पसंद करते हुए करना है। — माइक टायसन", "nl" to "Discipline is doen wat je haat, maar doen alsof je het liefhebt. — Mike Tyson", "pl" to "Dyscyplina to robienie tego, czego nienawidzisz, ale robienie tego, jakbyś to kochał. — Mike Tyson"
        ),
        "homeQuote1" to mapOf(
            "tr" to "Meşgul olmak yerine üretken olmaya odaklan.", "en" to "Focus on being productive instead of busy.", "es" to "Enfócate en ser productivo en lugar de estar ocupado.",
            "de" to "Konzentriere dich auf Produktivität statt auf Beschäftigung.", "fr" to "Concentrez-vous sur la productivité plutôt que sur l'occupation.", "it" to "Concentrati sulla produttività invece che sull'essere occupato.",
            "pt" to "Concentre-se em ser produtivo em vez de ocupado.", "ru" to "Фокусируйся на продуктивности, а не на занятости.", "ar" to "ركّز على الإنتاجية بدلاً من الانشغال.",
            "zh" to "专注于高效而非忙碌。", "ja" to "忙しくではなく、生産的に集中しよう。", "ko" to "바쁜 것보다 생산적으로 집중하라.",
            "hi" to "व्यस्त होने के बजाय उत्पादक होने पर ध्यान दें।", "nl" to "Focus op productiviteit in plaats van drukte.", "pl" to "Skup się na produktywności, a nie na zajętości."
        ),
        "homeQuote2" to mapOf(
            "tr" to "Odak noktan gerçekliğini belirler.", "en" to "Your focus determines your reality.", "es" to "Tu enfoque determina tu realidad.",
            "de" to "Dein Fokus bestimmt deine Realität.", "fr" to "Votre concentration détermine votre réalité.", "it" to "Il tuo focus determina la tua realtà.",
            "pt" to "Seu foco determina sua realidade.", "ru" to "Твой фокус определяет твою реальность.", "ar" to "تركيزك يحدد واقعك.",
            "zh" to "你的专注决定了你的现实。", "ja" to "あなたの集中が現実を決める。", "ko" to "당신의 집중이 현실을 결정한다.",
            "hi" to "आपका फोकस आपकी वास्तविकता तय करता है।", "nl" to "Jouw focus bepaalt jouw realiteit.", "pl" to "Twój fokus określa twoją rzeczywistość."
        ),
        "homeQuote3" to mapOf(
            "tr" to "Sessizce sıkı çalış, bırak gürültüyü başarın yapsın.", "en" to "Work hard in silence, let success be your noise.", "es" to "Trabaja duro en silencio, deja que el éxito haga el ruido.",
            "de" to "Arbeite hart im Stillen, lass den Erfolg den Lärm machen.", "fr" to "Travaillez dur en silence, laissez le succès faire du bruit.", "it" to "Lavora sodo in silenzio, lascia che il successo faccia rumore.",
            "pt" to "Trabalhe duro em silêncio, deixe o sucesso fazer o barulho.", "ru" to "Работай молча, пусть успех шумит за тебя.", "ar" to "اعمل بجد في صمت، ودع النجاح يصدر الضجيج.",
            "zh" to "默默努力，让成功发出声音。", "ja" to "黙って努力し、成功に騒がせよう。", "ko" to "조용히 열심히 일하고, 성공이 소리내게 하라.",
            "hi" to "चुपचाप कड़ी मेहनत करो, सफलता को शोर मचाने दो।", "nl" to "Werk hard in stilte, laat succes je geluid zijn.", "pl" to "Pracuj ciężko w ciszy, niech sukces robi hałas."
        ),
        "homeQuote4" to mapOf(
            "tr" to "Derin çalışma, 21. yüzyılın süper gücüdür.", "en" to "Deep work is the superpower of the 21st century.", "es" to "El trabajo profundo es el superpoder del siglo XXI.",
            "de" to "Tiefenarbeit ist die Superkraft des 21. Jahrhunderts.", "fr" to "Le travail profond est le superpouvoir du 21e siècle.", "it" to "Il lavoro profondo è il superpotere del XXI secolo.",
            "pt" to "O trabalho profundo é o superpoder do século XXI.", "ru" to "Глубокая работа — суперспособность XXI века.", "ar" to "العمل العميق هو القوة الخارقة للقرن الحادي والعشرين.",
            "zh" to "深度工作是21世纪的超能力。", "ja" to "ディープワークは21世紀の超能力だ。", "ko" to "딥 워크는 21세기의 초능력이다.",
            "hi" to "गहन कार्य 21वीं सदी की महाशक्ति है।", "nl" to "Diep werk is de superkracht van de 21e eeuw.", "pl" to "Praca głęboka to supermoc XXI wieku."
        ),
        "homeQuote5" to mapOf(
            "tr" to "Harika işler yapmanın tek yolu, yaptığın işi sevmektir.", "en" to "The only way to do great work is to love what you do.", "es" to "La única forma de hacer un gran trabajo es amar lo que haces.",
            "de" to "Der einzige Weg, großartige Arbeit zu leisten, ist das zu lieben, was man tut.", "fr" to "La seule façon de faire du bon travail est d'aimer ce que vous faites.", "it" to "L'unico modo per fare un ottimo lavoro è amare ciò che fai.",
            "pt" to "A única forma de fazer um ótimo trabalho é amar o que você faz.", "ru" to "Единственный способ делать великое дело — любить то, что делаешь.", "ar" to "الطريقة الوحيدة لإنجاز عمل عظيم هي أن تحب ما تفعله.",
            "zh" to "做出伟大工作的唯一途径就是热爱你所做的事。", "ja" to "素晴らしい仕事をする唯一の方法は、自分のやっていることを愛することだ。", "ko" to "위대한 일을 하는 유일한 방법은 하는 일을 사랑하는 것이다.",
            "hi" to "महान कार्य करने का एकमात्र तरीका अपने काम से प्यार करना है।", "nl" to "De enige manier om geweldig werk te doen is houden van wat je doet.", "pl" to "Jedyny sposób na świetną pracę to kochać to, co robisz."
        ),
        "library" to mapOf(
            "tr" to "Kütüphane", "en" to "Library", "es" to "Biblioteca",
            "de" to "Bibliothek", "fr" to "Bibliothèque", "it" to "Libreria",
            "pt" to "Biblioteca", "ru" to "Библиотека", "ar" to "المكتبة",
            "zh" to "图书馆", "ja" to "ライブラリ", "ko" to "라이브러리",
            "hi" to "पुस्तकालय", "nl" to "Bibliotheek", "pl" to "Biblioteka"
        ),
        "searchBooks" to mapOf(
            "tr" to "Kitaplarda ara...", "en" to "Search books...", "es" to "Buscar libros...",
            "de" to "Bücher suchen...", "fr" to "Rechercher des livres...", "it" to "Cerca libri...",
            "pt" to "Pesquisar livros...", "ru" to "Искать книги...", "ar" to "البحث عن الكتب...",
            "zh" to "搜索书籍...", "ja" to "本を検索...", "ko" to "책 검색...",
            "hi" to "किताबें खोजें...", "nl" to "Boeken zoeken...", "pl" to "Szukaj książek..."
        ),
        "bookDetails" to mapOf(
            "tr" to "Kitap Detayları", "en" to "Book Details", "es" to "Detalles del libro",
            "de" to "Buchdetails", "fr" to "Détails du livre", "it" to "Dettagli del libro",
            "pt" to "Detalhes do livro", "ru" to "Детали книги", "ar" to "تفاصيل الكتاب",
            "zh" to "书籍详情", "ja" to "本の詳細", "ko" to "책 세부정보",
            "hi" to "पुस्तक विवरण", "nl" to "Boekdetails", "pl" to "Szczegóły książki"
        ),
        "readBook" to mapOf(
            "tr" to "Oku", "en" to "Read", "es" to "Leer",
            "de" to "Lesen", "fr" to "Lire", "it" to "Leggi",
            "pt" to "Ler", "ru" to "Читать", "ar" to "اقرأ",
            "zh" to "阅读", "ja" to "読む", "ko" to "읽기",
            "hi" to "पढ़ें", "nl" to "Lezen", "pl" to "Czytaj"
        ),
        "aiSummary" to mapOf(
            "tr" to "AI Özeti", "en" to "AI Summary", "es" to "Resumen IA",
            "de" to "KI-Zusammenfassung", "fr" to "Résumé IA", "it" to "Riepilogo IA",
            "pt" to "Resumo IA", "ru" to "ИИ-резюме", "ar" to "ملخص الذكاء الاصطناعي",
            "zh" to "AI摘要", "ja" to "AI要約", "ko" to "AI 요약",
            "hi" to "एआई सारांश", "nl" to "AI-samenvatting", "pl" to "Podsumowanie AI"
        ),
        "askAboutBook" to mapOf(
            "tr" to "Kitap Hakkında Sor", "en" to "Ask About Book", "es" to "Preguntar sobre el libro",
            "de" to "Zum Buch fragen", "fr" to "Poser une question sur le livre", "it" to "Chiedi sul libro",
            "pt" to "Perguntar sobre o livro", "ru" to "Спросить о книге", "ar" to "اسأل عن الكتاب",
            "zh" to "关于书籍提问", "ja" to "本について質問", "ko" to "책에 대해 질문",
            "hi" to "पुस्तक के बारे में पूछें", "nl" to "Vraag over het boek", "pl" to "Zapytaj o książkę"
        ),
        "researchCenter" to mapOf(
            "tr" to "Araştırma Merkezi", "en" to "Research Center", "es" to "Centro de investigación",
            "de" to "Forschungszentrum", "fr" to "Centre de recherche", "it" to "Centro di ricerca",
            "pt" to "Centro de pesquisa", "ru" to "Исследовательский центр", "ar" to "مركز الأبحاث",
            "zh" to "研究中心", "ja" to "研究センター", "ko" to "연구 센터",
            "hi" to "अनुसंधान केंद्र", "nl" to "Onderzoekscentrum", "pl" to "Centrum badawcze"
        ),
        "researchTopic" to mapOf(
            "tr" to "Araştırma konusu...", "en" to "Research topic...", "es" to "Tema de investigación...",
            "de" to "Forschungsthema...", "fr" to "Sujet de recherche...", "it" to "Argomento di ricerca...",
            "pt" to "Tópico de pesquisa...", "ru" to "Тема исследования...", "ar" to "موضوع البحث...",
            "zh" to "研究主题...", "ja" to "研究テーマ...", "ko" to "연구 주제...",
            "hi" to "शोध विषय...", "nl" to "Onderwerp...", "pl" to "Temat badawczy..."
        ),
        "research" to mapOf(
            "tr" to "Araştır", "en" to "Research", "es" to "Investigar",
            "de" to "Forschen", "fr" to "Rechercher", "it" to "Ricerca",
            "pt" to "Pesquisar", "ru" to "Исследовать", "ar" to "بحث",
            "zh" to "研究", "ja" to "調査", "ko" to "연구",
            "hi" to "अनुसंधान", "nl" to "Onderzoeken", "pl" to "Badaj"
        ),
        "noBooks" to mapOf(
            "tr" to "Henüz kitap yok", "en" to "No books yet", "es" to "Aún no hay libros",
            "de" to "Noch keine Bücher", "fr" to "Pas encore de livres", "it" to "Nessun libro ancora",
            "pt" to "Ainda não há livros", "ru" to "Книг пока нет", "ar" to "لا توجد كتب بعد",
            "zh" to "还没有书籍", "ja" to "まだ本がありません", "ko" to "아직 책이 없습니다",
            "hi" to "अभी तक कोई किताब नहीं", "nl" to "Nog geen boeken", "pl" to "Brak książek"
        ),
        "importingBook" to mapOf(
            "tr" to "Kitap içe aktarılıyor...", "en" to "Importing book...", "es" to "Importando libro...",
            "de" to "Buch wird importiert...", "fr" to "Importation du livre...", "it" to "Importazione del libro...",
            "pt" to "Importando livro...", "ru" to "Импорт книги...", "ar" to "جاري استيراد الكتاب...",
            "zh" to "正在导入书籍...", "ja" to "本をインポート中...", "ko" to "책 가져오는 중...",
            "hi" to "किताब आयात की जा रही है...", "nl" to "Boek importeren...", "pl" to "Importowanie książki..."
        ),
        "extractingText" to mapOf(
            "tr" to "Metin çıkarılıyor...", "en" to "Extracting text...", "es" to "Extrayendo texto...",
            "de" to "Text wird extrahiert...", "fr" to "Extraction du texte...", "it" to "Estrazione del testo...",
            "pt" to "Extraindo texto...", "ru" to "Извлечение текста...", "ar" to "جاري استخراج النص...",
            "zh" to "正在提取文本...", "ja" to "テキスト抽出中...", "ko" to "텍스트 추출 중...",
            "hi" to "पाठ निकाला जा रहा है...", "nl" to "Tekst extraheren...", "pl" to "Wyodrębnianie tekstu..."
        ),
        "readingProgress" to mapOf(
            "tr" to "Okuma İlerlemesi", "en" to "Reading Progress", "es" to "Progreso de lectura",
            "de" to "Lese fortschritt", "fr" to "Progression de lecture", "it" to "Progresso di lettura",
            "pt" to "Progresso de leitura", "ru" to "Прогресс чтения", "ar" to "تقدم القراءة",
            "zh" to "阅读进度", "ja" to "読書進捗", "ko" to "독서 진행",
            "hi" to "पढ़ने की प्रगति", "nl" to "Leesvoortgang", "pl" to "Postęp czytania"
        ),
        "deleteBook" to mapOf(
            "tr" to "Sil", "en" to "Delete", "es" to "Eliminar",
            "de" to "Löschen", "fr" to "Supprimer", "it" to "Elimina",
            "pt" to "Excluir", "ru" to "Удалить", "ar" to "حذف",
            "zh" to "删除", "ja" to "削除", "ko" to "삭제",
            "hi" to "हटाएं", "nl" to "Verwijderen", "pl" to "Usuń"
        ),
        "askQuestion" to mapOf(
            "tr" to "Soru sor...", "en" to "Ask a question...", "es" to "Haz una pregunta...",
            "de" to "Frage stellen...", "fr" to "Poser une question...", "it" to "Fai una domanda...",
            "pt" to "Faça uma pergunta...", "ru" to "Задать вопрос...", "ar" to "اطرح سؤالاً...",
            "zh" to "提问...", "ja" to "質問する...", "ko" to "질문하기...",
            "hi" to "प्रश्न पूछें...", "nl" to "Stel een vraag...", "pl" to "Zadaj pytanie..."
        )
    ) }

    private val STRINGS: Map<String, Map<String, String>> by lazy { STRINGS_PART1 + STRINGS_PART2 }

    fun get(code: String, key: String): String =
        STRINGS[key]?.get(code) ?: STRINGS[key]?.get("en") ?: key

    fun langMap(code: String): Map<String, String> {
        val result = HashMap<String, String>()
        for ((key, _) in STRINGS) {
            result[key] = get(code, key)
        }
        return result
    }

    private val EN_REVERSE: Map<String, Map<String, String>> by lazy {
        val map = HashMap<String, Map<String, String>>()
        for ((_, translations) in STRINGS) {
            val en = translations["en"] ?: continue
            if (!map.containsKey(en)) map[en] = translations
        }
        map
    }

    fun tByEn(code: String, en: String): String? =
        EN_REVERSE[en]?.get(code) ?: EN_REVERSE[en]?.get("en")
}
