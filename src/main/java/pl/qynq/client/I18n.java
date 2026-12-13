package pl.qynq.client;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Tłumaczenia interfejsu. Kluczem jest tekst źródłowy (po polsku), kolumny: pl, en, es, de, fr, pt, ru.
 * Brak tłumaczenia = tekst zostaje bez zmian.
 */
public final class I18n {
    public static final String[] CODES = {"pl", "en", "es", "de", "fr", "pt", "ru"};
    public static final String[] NAMES = {"Polski", "English", "Español", "Deutsch", "Français", "Português", "Русский"};
    private static final Map<String, String[]> MAP = new HashMap<>();

    private static void add(String... row) { MAP.put(row[0], row); }

    public static int index() {
        String l = Config.I.lang;
        for (int i = 0; i < CODES.length; i++) if (CODES[i].equals(l)) return i;
        return 0;
    }

    /** Tłumaczy tekst na wybrany język. */
    public static String t(String s) {
        if (s == null) return null;
        int i = index();
        if (i == 0) return s;
        String[] r = MAP.get(s);
        return r == null || r.length <= i ? s : r[i];
    }

    /** Tłumaczy szablon i podstawia argumenty (String.format). */
    public static String f(String template, Object... args) {
        return String.format(Locale.ROOT, t(template), args);
    }

    static {
        add("Ciemny", "Dark", "Oscuro", "Dunkel", "Sombre", "Escuro", "Тёмный");
        add("Żółty zmierzch", "Yellow dusk", "Crepúsculo amarillo", "Gelbe Dämmerung", "Crépuscule jaune", "Crepúsculo amarelo", "Жёлтые сумерки");
        add("Granat", "Navy", "Azul marino", "Marineblau", "Bleu marine", "Azul-marinho", "Тёмно-синий");
        add("Fiolet", "Violet", "Violeta", "Violett", "Violet", "Violeta", "Фиолетовый");
        add("Czerwień", "Red", "Rojo", "Rot", "Rouge", "Vermelho", "Красный");
        add("Zieleń", "Green", "Verde", "Grün", "Vert", "Verde", "Зелёный");
        add("Szary", "Gray", "Gris", "Grau", "Gris", "Cinza", "Серый");
        add("Wytrzymałość", "Durability", "Durabilidad", "Haltbarkeit", "Durabilité", "Durabilidade", "Прочность");
        add("Procent", "Percent", "Porcentaje", "Prozent", "Pourcentage", "Porcentagem", "Проценты");
        add("Brak", "None", "Ninguno", "Keine", "Aucun", "Nenhum", "Нет");
        add("Odcień", "Hue", "Tono", "Farbton", "Teinte", "Matiz", "Оттенок");
        add("Nasycenie", "Saturation", "Saturación", "Sättigung", "Saturation", "Saturação", "Насыщ.");
        add("Jasność", "Brightness", "Brillo", "Helligkeit", "Luminosité", "Brilho", "Яркость");
        add("Wejdź do świata, by przeciągać elementy.", "Join a world to drag elements.", "Entra a un mundo para arrastrar elementos.", "Betritt eine Welt, um Elemente zu verschieben.", "Rejoins un monde pour déplacer les éléments.", "Entre em um mundo para arrastar os elementos.", "Зайдите в мир, чтобы перетаскивать элементы.");
        add("Przeciągaj elementy myszą, kółko = rozmiar", "Drag elements with the mouse, wheel = size", "Arrastra elementos con el ratón, rueda = tamaño", "Elemente mit der Maus ziehen, Mausrad = Größe", "Déplace les éléments à la souris, molette = taille", "Arraste os elementos com o mouse, roda = tamanho", "Перетаскивайте элементы мышью, колесо = размер");
        add("ELEMENTY", "ELEMENTS", "ELEMENTOS", "ELEMENTE", "ÉLÉMENTS", "ELEMENTOS", "ЭЛЕМЕНТЫ");
        add("USTAWIENIA: ", "SETTINGS: ", "AJUSTES: ", "EINSTELLUNGEN: ", "PARAMÈTRES : ", "AJUSTES: ", "НАСТРОЙКИ: ");
        add("Rozmiar", "Size", "Tamaño", "Größe", "Taille", "Tamanho", "Размер");
        add("Przezroczystość", "Opacity", "Opacidad", "Deckkraft", "Opacité", "Opacidade", "Прозрачность");
        add("Tło", "Background", "Fondo", "Hintergrund", "Arrière-plan", "Fundo", "Фон");
        add("Kolor", "Color", "Color", "Farbe", "Couleur", "Cor", "Цвет");
        add("Zastosuj ten kolor do wszystkich elementów", "Apply this color to all elements", "Aplicar este color a todos los elementos", "Diese Farbe auf alle Elemente anwenden", "Appliquer cette couleur à tous les éléments", "Aplicar esta cor a todos os elementos", "Применить цвет ко всем элементам");
        add("Reset pozycji", "Reset position", "Restablecer posición", "Position zurücksetzen", "Réinit. position", "Redefinir posição", "Сброс позиции");
        add("Reset elementu", "Reset element", "Restablecer elemento", "Element zurücksetzen", "Réinit. élément", "Redefinir elemento", "Сброс элемента");
        add("PROFILE HUD", "HUD PROFILES", "PERFILES DE HUD", "HUD-PROFILE", "PROFILS HUD", "PERFIS DE HUD", "ПРОФИЛИ HUD");
        add("Zapisz bieżący układ jako nowy profil", "Save current layout as new profile", "Guardar diseño actual como perfil nuevo", "Aktuelles Layout als neues Profil speichern", "Enregistrer la disposition actuelle en profil", "Salvar layout atual como novo perfil", "Сохранить текущую раскладку как профиль");
        add("Profil ", "Profile ", "Perfil ", "Profil ", "Profil ", "Perfil ", "Профиль ");
        add("Wczytaj", "Load", "Cargar", "Laden", "Charger", "Carregar", "Загрузить");
        add("Szukaj modów...", "Search mods...", "Buscar mods...", "Mods suchen...", "Chercher des mods...", "Buscar mods...", "Поиск модов...");
        add("Odśwież", "Refresh", "Actualizar", "Aktualisieren", "Actualiser", "Atualizar", "Обновить");
        add("Folder", "Folder", "Carpeta", "Ordner", "Dossier", "Pasta", "Папка");
        add("Aby zainstalować mod: przeciągnij plik .jar na okno gry.", "To install a mod: drag a .jar file onto the game window.", "Para instalar un mod: arrastra un archivo .jar a la ventana del juego.", "Mod installieren: .jar-Datei auf das Spielfenster ziehen.", "Pour installer un mod : glisse un fichier .jar sur la fenêtre du jeu.", "Para instalar um mod: arraste um arquivo .jar para a janela do jogo.", "Чтобы установить мод, перетащите .jar-файл в окно игры.");
        add("WBUDOWANE (przełączane od razu)", "BUILT-IN (toggle instantly)", "INTEGRADOS (cambio inmediato)", "INTEGRIERT (sofort schaltbar)", "INTÉGRÉS (activation immédiate)", "INTEGRADOS (alterna na hora)", "ВСТРОЕННЫЕ (мгновенно)");
        add("ZEWNĘTRZNE MODY (folder mods, zmiany po restarcie)", "EXTERNAL MODS (mods folder, restart required)", "MODS EXTERNOS (carpeta mods, requiere reinicio)", "EXTERNE MODS (mods-Ordner, Neustart nötig)", "MODS EXTERNES (dossier mods, redémarrage requis)", "MODS EXTERNOS (pasta mods, requer reinício)", "ВНЕШНИЕ МОДЫ (папка mods, нужен перезапуск)");
        add(" - skanowanie...", " - scanning...", " - escaneando...", " - Suche läuft...", " - analyse...", " - verificando...", " - сканирование...");
        add(" [ten klient]", " [this client]", " [este cliente]", " [dieser Client]", " [ce client]", " [este cliente]", " [этот клиент]");
        add(" [nowy]", " [new]", " [nuevo]", " [neu]", " [nouveau]", " [novo]", " [новый]");
        add(" [wyłączony]", " [disabled]", " [desactivado]", " [deaktiviert]", " [désactivé]", " [desativado]", " [отключён]");
        add("Zależności: ", "Dependencies: ", "Dependencias: ", "Abhängigkeiten: ", "Dépendances : ", "Dependências: ", "Зависимости: ");
        add("Na pewno?", "Sure?", "¿Seguro?", "Sicher?", "Sûr ?", "Certeza?", "Точно?");
        add("Usuń", "Delete", "Eliminar", "Löschen", "Supprimer", "Excluir", "Удалить");
        add("Wymagany restart gry, aby zastosować zmiany w modach.", "Restart the game to apply mod changes.", "Reinicia el juego para aplicar los cambios de mods.", "Spiel neu starten, um Mod-Änderungen zu übernehmen.", "Redémarre le jeu pour appliquer les changements.", "Reinicie o jogo para aplicar as alterações dos mods.", "Перезапустите игру, чтобы применить изменения модов.");
        add("EKWIPUNEK (zapisane układy)", "INVENTORY (saved layouts)", "INVENTARIO (diseños guardados)", "INVENTAR (gespeicherte Layouts)", "INVENTAIRE (dispositions enregistrées)", "INVENTÁRIO (layouts salvos)", "ИНВЕНТАРЬ (сохранённые раскладки)");
        add("Auto-układanie po otwarciu enderchestu", "Auto-arrange when opening the ender chest", "Ordenar al abrir el cofre de Ender", "Automatisch sortieren beim Öffnen der Endertruhe", "Ranger auto à l'ouverture du coffre de l'Ender", "Organizar ao abrir o baú do Ender", "Авторасстановка при открытии сундука Края");
        add("Opóźnienie kliknięć", "Click delay", "Retraso de clics", "Klick-Verzögerung", "Délai des clics", "Atraso de cliques", "Задержка кликов");
        add("Zapisz bieżący ekwipunek jako nowy układ", "Save current inventory as new layout", "Guardar inventario actual como diseño nuevo", "Aktuelles Inventar als neues Layout speichern", "Enregistrer l'inventaire actuel comme disposition", "Salvar inventário atual como novo layout", "Сохранить инвентарь как новую раскладку");
        add(" przedm.)", " items)", " objetos)", " Items)", " objets)", " itens)", " предм.)");
        add("Aktywny", "Active", "Activo", "Aktiv", "Actif", "Ativo", "Активен");
        add("Wybierz", "Select", "Elegir", "Wählen", "Choisir", "Escolher", "Выбрать");
        add("W ekwipunku i skrzyni są przyciski 'EQ: zapisz' / 'EQ: ułóż' (prawy górny róg).", "Inventory and chests have 'EQ: save' / 'EQ: arrange' buttons (top right).", "El inventario y los cofres tienen botones 'EQ: guardar' / 'EQ: ordenar' (arriba a la derecha).", "Inventar und Truhen haben 'EQ: speichern' / 'EQ: sortieren' (oben rechts).", "L'inventaire et les coffres ont des boutons 'EQ : enreg.' / 'EQ : ranger' (en haut à droite).", "Inventário e baús têm botões 'EQ: salvar' / 'EQ: organizar' (canto superior direito).", "В инвентаре и сундуках есть кнопки 'EQ: сохр.' / 'EQ: расст.' (справа сверху).");
        add("Serwer może uznać szybkie klikanie za makro - zwiększ opóźnienie, jeśli blokuje.", "The server may treat fast clicking as a macro - increase the delay if it blocks you.", "El servidor puede considerar los clics rápidos una macro; aumenta el retraso si te bloquea.", "Der Server könnte schnelles Klicken als Makro werten – erhöhe die Verzögerung, falls er blockt.", "Le serveur peut voir les clics rapides comme une macro ; augmente le délai en cas de blocage.", "O servidor pode considerar cliques rápidos uma macro; aumente o atraso se bloquear.", "Сервер может счесть быстрые клики макросом — увеличьте задержку, если блокирует.");
        add("KOMPATYBILNOŚĆ", "COMPATIBILITY", "COMPATIBILIDAD", "KOMPATIBILITÄT", "COMPATIBILITÉ", "COMPATIBILIDADE", "СОВМЕСТИМОСТЬ");
        add("wykryty - działa razem z klientem", "detected - works with the client", "detectado - funciona con el cliente", "erkannt - funktioniert mit dem Client", "détecté - fonctionne avec le client", "detectado - funciona com o cliente", "найден - работает с клиентом");
        add("nie wykryty (zalecany; wrzuć jego .jar na okno gry w MODS)", "not detected (recommended; drop its .jar onto the game window in MODS)", "no detectado (recomendado; arrastra su .jar a la ventana en MODS)", "nicht erkannt (empfohlen; .jar im Tab MODS aufs Fenster ziehen)", "non détecté (recommandé ; glisse son .jar sur la fenêtre dans MODS)", "não detectado (recomendado; arraste o .jar para a janela em MODS)", "не найден (рекомендуется; перетащите .jar в окно во вкладке MODS)");
        add("TŁO MENU", "MENU BACKGROUND", "FONDO DEL MENÚ", "MENÜ-HINTERGRUND", "FOND DU MENU", "FUNDO DO MENU", "ФОН МЕНЮ");
        add("Motyw", "Theme", "Tema", "Design", "Thème", "Tema", "Тема");
        add("Przyciemnienie", "Dimming", "Oscurecimiento", "Abdunklung", "Assombrissement", "Escurecimento", "Затемнение");
        add("W świecie tło jest półprzezroczyste; w menu głównym pełne.", "In a world the background is translucent; on the main menu it is solid.", "En un mundo el fondo es translúcido; en el menú principal es sólido.", "In der Welt ist der Hintergrund durchscheinend, im Hauptmenü deckend.", "Dans un monde le fond est translucide ; dans le menu principal il est opaque.", "Em um mundo o fundo é translúcido; no menu principal é sólido.", "В мире фон полупрозрачный, в главном меню — сплошной.");
        add("Tryb przełączany (zamiast przytrzymania)", "Toggle mode (instead of hold)", "Modo alternar (en vez de mantener)", "Umschaltmodus (statt Halten)", "Mode bascule (au lieu de maintenir)", "Modo alternar (em vez de segurar)", "Режим переключения (вместо удержания)");
        add("Widok z 3. osoby podczas freelook", "Third-person view while freelooking", "Vista en tercera persona al mirar libremente", "Third-Person-Ansicht beim Freelook", "Vue à la 3e personne pendant le freelook", "Visão em 3ª pessoa durante o freelook", "Вид от 3-го лица при freelook");
        add("Klawisz: Left Alt (zmiana w Sterowaniu). Włącz moduł w MODS.", "Key: Left Alt (change in Controls). Enable the module in MODS.", "Tecla: Alt izq. (cámbiala en Controles). Activa el módulo en MODS.", "Taste: Linke Alt (in Steuerung änderbar). Modul unter MODS aktivieren.", "Touche : Alt gauche (modifiable dans Commandes). Active le module dans MODS.", "Tecla: Alt esq. (altere em Controles). Ative o módulo em MODS.", "Клавиша: Left Alt (меняется в Управлении). Включите модуль в MODS.");
        add("Układ", "Layout", "Disposición", "Layout", "Disposition", "Layout", "Раскладка");
        add("Poziomy", "Horizontal", "Horizontal", "Horizontal", "Horizontal", "Horizontal", "Горизонтально");
        add("Pionowy", "Vertical", "Vertical", "Vertikal", "Vertical", "Vertical", "Вертикально");
        add("Tekst", "Text", "Texto", "Text", "Texte", "Texto", "Текст");
        add("Pokaż przedmiot z ręki", "Show held item", "Mostrar objeto en mano", "Gehaltenes Item anzeigen", "Afficher l'objet en main", "Mostrar item na mão", "Показывать предмет в руке");
        add("ARMOR WARNING (ostrzeżenie na środku ekranu)", "ARMOR WARNING (center-screen alert)", "AVISO DE ARMADURA (alerta en el centro)", "RÜSTUNGSWARNUNG (Hinweis in Bildschirmmitte)", "ALERTE ARMURE (au centre de l'écran)", "AVISO DE ARMADURA (alerta no centro)", "ПРЕДУПРЕЖДЕНИЕ О БРОНЕ (в центре экрана)");
        add("Próg ostrzeżenia", "Warning threshold", "Umbral de aviso", "Warnschwelle", "Seuil d'alerte", "Limite do aviso", "Порог предупреждения");
        add("Czas wyświetlania", "Display time", "Tiempo de aviso", "Anzeigedauer", "Durée d'affichage", "Tempo de exibição", "Время показа");
        add("Powtarzaj co 30 s, gdy nadal niski", "Repeat every 30 s while still low", "Repetir cada 30 s si sigue bajo", "Alle 30 s wiederholen, solange niedrig", "Répéter toutes les 30 s tant que c'est bas", "Repetir a cada 30 s enquanto baixo", "Повторять каждые 30 с, пока мало");
        add("Pokaż testowe ostrzeżenie (zamknij menu, by zobaczyć)", "Show test warning (close the menu to see it)", "Mostrar aviso de prueba (cierra el menú para verlo)", "Testwarnung anzeigen (Menü schließen, um sie zu sehen)", "Afficher une alerte test (ferme le menu pour la voir)", "Mostrar aviso de teste (feche o menu para ver)", "Тестовое предупреждение (закройте меню, чтобы увидеть)");
        add("ITEM ANIMATION (rozmiar i zamach przedmiotów)", "ITEM ANIMATION (item size and swing)", "ANIMACIÓN DE OBJETOS (tamaño y golpe)", "ITEM-ANIMATION (Größe und Schlag)", "ANIMATION D'OBJET (taille et coup)", "ANIMAÇÃO DE ITENS (tamanho e golpe)", "АНИМАЦИЯ ПРЕДМЕТОВ (размер и взмах)");
        add("Tylko miecze", "Swords only", "Solo espadas", "Nur Schwerter", "Épées uniquement", "Somente espadas", "Только мечи");
        add("Miecze i narzędzia", "Swords and tools", "Espadas y herramientas", "Schwerter und Werkzeuge", "Épées et outils", "Espadas e ferramentas", "Мечи и инструменты");
        add("Wszystkie przedmioty", "All items", "Todos los objetos", "Alle Items", "Tous les objets", "Todos os itens", "Все предметы");
        add("Zastosuj do", "Apply to", "Aplicar a", "Anwenden auf", "Appliquer à", "Aplicar a", "Применить к");
        add("Rozmiar przedmiotu", "Item size", "Tamaño del objeto", "Item-Größe", "Taille de l'objet", "Tamanho do item", "Размер предмета");
        add("Pozycja w poziomie", "Horizontal position", "Posición horizontal", "Horizontale Position", "Position horizontale", "Posição horizontal", "Позиция по горизонтали");
        add("Pozycja w pionie", "Vertical position", "Posición vertical", "Vertikale Position", "Position verticale", "Posição vertical", "Позиция по вертикали");
        add("Opuszczanie przy ataku", "Lowering on attack", "Bajada al atacar", "Absenken beim Angriff", "Baisse à l'attaque", "Abaixar ao atacar", "Опускание при ударе");
        add("Pochylenie w spoczynku", "Idle tilt", "Inclinación en reposo", "Neigung im Ruhezustand", "Inclinaison au repos", "Inclinação em repouso", "Наклон в покое");
        add("Kąt zamachu", "Swing angle", "Ángulo de golpe", "Schlagwinkel", "Angle du coup", "Ângulo do golpe", "Угол взмаха");
        add("Przywróć domyślne ustawienia animacji", "Restore default animation settings", "Restaurar animación predeterminada", "Standard-Animation wiederherstellen", "Rétablir l'animation par défaut", "Restaurar animação padrão", "Вернуть настройки анимации по умолчанию");
        add("Zastąp domyślny zamach", "Replace default swing", "Reemplazar el golpe predeterminado", "Standard-Schlag ersetzen", "Remplacer le coup par défaut", "Substituir o golpe padrão", "Заменить стандартный взмах");
        add("Działa w pierwszej osobie w głównej ręce; nie dotyczy map, kuszy i używania przedmiotów (jedzenie, łuk, tarcza).", "Works in first person in the main hand; not for maps, crossbows or while using items (eating, bow, shield).", "Funciona en primera persona con la mano principal; no afecta a mapas, ballestas ni al usar objetos (comer, arco, escudo).", "Funktioniert in der Ich-Perspektive mit der Haupthand; nicht für Karten, Armbrüste oder beim Benutzen von Items (Essen, Bogen, Schild).", "Fonctionne à la première personne avec la main principale ; pas pour les cartes, arbalètes ni pendant l'utilisation d'objets (manger, arc, bouclier).", "Funciona em primeira pessoa na mão principal; não vale para mapas, bestas nem ao usar itens (comer, arco, escudo).", "Работает от первого лица в основной руке; не для карт, арбалетов и при использовании предметов (еда, лук, щит).");
        add("Przybliżenie", "Magnification", "Aumento", "Vergrößerung", "Grossissement", "Ampliação", "Увеличение");
        add("Płynny zoom", "Smooth zoom", "Zoom suave", "Sanfter Zoom", "Zoom fluide", "Zoom suave", "Плавный зум");
        add("Krzyż", "Cross", "Cruz", "Kreuz", "Croix", "Cruz", "Крест");
        add("Kropka", "Dot", "Punto", "Punkt", "Point", "Ponto", "Точка");
        add("Koło", "Circle", "Círculo", "Kreis", "Cercle", "Círculo", "Круг");
        add("Kwadrat", "Square", "Cuadrado", "Quadrat", "Carré", "Quadrado", "Квадрат");
        add("Styl", "Style", "Estilo", "Stil", "Style", "Estilo", "Стиль");
        add("Przerwa", "Gap", "Espacio", "Abstand", "Écart", "Espaço", "Зазор");
        add("Grubość", "Thickness", "Grosor", "Dicke", "Épaisseur", "Espessura", "Толщина");
        add("Włącz moduł 'Custom Crosshair' w zakładce MODS.", "Enable the 'Custom Crosshair' module in the MODS tab.", "Activa el módulo 'Custom Crosshair' en la pestaña MODS.", "Aktiviere das Modul 'Custom Crosshair' im Tab MODS.", "Active le module 'Custom Crosshair' dans l'onglet MODS.", "Ative o módulo 'Custom Crosshair' na aba MODS.", "Включите модуль 'Custom Crosshair' во вкладке MODS.");
        add("Wiadomość", "Message", "Mensaje", "Nachricht", "Message", "Mensagem", "Сообщение");
        add("Opóźnienie", "Delay", "Retraso", "Verzögerung", "Délai", "Atraso", "Задержка");
        add("Wzorce wykrywania: pole ggPatterns w qynqclient.json", "Detection patterns: ggPatterns field in qynqclient.json", "Patrones de detección: campo ggPatterns en qynqclient.json", "Erkennungsmuster: Feld ggPatterns in qynqclient.json", "Motifs de détection : champ ggPatterns dans qynqclient.json", "Padrões de detecção: campo ggPatterns em qynqclient.json", "Шаблоны: поле ggPatterns в qynqclient.json");
        add("Otwórz folder", "Open folder", "Abrir carpeta", "Ordner öffnen", "Ouvrir le dossier", "Abrir pasta", "Открыть папку");
        add("Odśwież statystyki", "Refresh stats", "Actualizar estadísticas", "Statistik aktualisieren", "Actualiser les stats", "Atualizar estatísticas", "Обновить статистику");
        add("Klawisze zmienisz w Opcje > Sterowanie > QYNQ Client.", "Change keys in Options > Controls > QYNQ Client.", "Cambia las teclas en Opciones > Controles > QYNQ Client.", "Tasten unter Optionen > Steuerung > QYNQ Client ändern.", "Change les touches dans Options > Commandes > QYNQ Client.", "Altere as teclas em Opções > Controles > QYNQ Client.", "Клавиши меняются в Настройки > Управление > QYNQ Client.");
        add("Otwórz folder konfiguracji", "Open config folder", "Abrir carpeta de configuración", "Konfigurationsordner öffnen", "Ouvrir le dossier de config", "Abrir pasta de configuração", "Открыть папку конфигурации");
        add("MODY", "MODS", "MODS", "MODS", "MODS", "MODS", "МОДЫ");
        add("USTAWIENIA", "SETTINGS", "AJUSTES", "OPTIONEN", "OPTIONS", "AJUSTES", "НАСТРОЙКИ");
        add("WASD, LPM, PPM i SPACE na ekranie", "WASD, LMB, RMB and SPACE on screen", "WASD, clic izq./der. y ESPACIO en pantalla", "WASD, LMB, RMB und LEERTASTE auf dem Bildschirm", "WASD, clic gauche/droit et ESPACE à l'écran", "WASD, botões do mouse e ESPAÇO na tela", "WASD, ЛКМ, ПКМ и ПРОБЕЛ на экране");
        add("Licznik klatek na sekundę", "Frames per second counter", "Contador de fotogramas por segundo", "Bilder-pro-Sekunde-Zähler", "Compteur d'images par seconde", "Contador de quadros por segundo", "Счётчик кадров в секунду");
        add("Kliknięcia na sekundę", "Clicks per second", "Clics por segundo", "Klicks pro Sekunde", "Clics par seconde", "Cliques por segundo", "Клики в секунду");
        add("Opóźnienie do serwera", "Latency to the server", "Latencia al servidor", "Latenz zum Server", "Latence vers le serveur", "Latência até o servidor", "Задержка до сервера");
        add("Współrzędne XYZ i kierunek patrzenia", "XYZ coordinates and facing direction", "Coordenadas XYZ y dirección de mirada", "XYZ-Koordinaten und Blickrichtung", "Coordonnées XYZ et direction du regard", "Coordenadas XYZ e direção do olhar", "Координаты XYZ и направление взгляда");
        add("Informacje o biomie i wymiarze", "Biome and dimension info", "Información de bioma y dimensión", "Biom- und Dimensionsinfos", "Infos sur le biome et la dimension", "Informações de bioma e dimensão", "Информация о биоме и измерении");
        add("Pancerz z wytrzymałością", "Armor with durability", "Armadura con durabilidad", "Rüstung mit Haltbarkeit", "Armure avec durabilité", "Armadura com durabilidade", "Броня с прочностью");
        add("Aktywne efekty mikstur", "Active potion effects", "Efectos de poción activos", "Aktive Trankeffekte", "Effets de potion actifs", "Efeitos de poção ativos", "Активные эффекты зелий");
        add("Przytrzymaj klawisz (domyślnie C), aby przybliżyć", "Hold the key (default C) to zoom in", "Mantén la tecla (por defecto C) para acercar", "Taste halten (Standard C) zum Heranzoomen", "Maintiens la touche (C par défaut) pour zoomer", "Segure a tecla (padrão C) para aproximar", "Удерживайте клавишу (по умолчанию C) для приближения");
        add("Klawisz V włącza/wyłącza stały sprint", "Key V toggles permanent sprint", "La tecla V activa/desactiva el sprint continuo", "Taste V schaltet Dauersprint um", "La touche V active/désactive le sprint permanent", "A tecla V liga/desliga a corrida contínua", "Клавиша V включает/выключает постоянный бег");
        add("Pełna jasność (klawisz B)", "Full brightness (key B)", "Brillo máximo (tecla B)", "Volle Helligkeit (Taste B)", "Luminosité maximale (touche B)", "Brilho máximo (tecla B)", "Полная яркость (клавиша B)");
        add("Klawisze: otwórz folder zrzutów / usuń ostatni zrzut", "Keys: open screenshots folder / delete last screenshot", "Teclas: abrir carpeta de capturas / eliminar la última", "Tasten: Screenshot-Ordner öffnen / letzten löschen", "Touches : ouvrir le dossier / supprimer la dernière capture", "Teclas: abrir pasta de capturas / excluir a última", "Клавиши: открыть папку скриншотов / удалить последний");
        add("Własny celownik (styl/rozmiar/kolor w Settings)", "Custom crosshair (style/size/color in Settings)", "Mira personalizada (estilo/tamaño/color en Ajustes)", "Eigenes Fadenkreuz (Stil/Größe/Farbe in Optionen)", "Viseur personnalisé (style/taille/couleur dans Options)", "Mira personalizada (estilo/tamanho/cor em Ajustes)", "Свой прицел (стиль/размер/цвет в настройках)");
        add("Wysyła wiadomość po wykryciu końca gry na czacie", "Sends a message when the end of a game is detected in chat", "Envía un mensaje al detectar el final de la partida en el chat", "Sendet eine Nachricht, wenn das Spielende im Chat erkannt wird", "Envoie un message quand la fin de partie est détectée dans le chat", "Envia uma mensagem ao detectar o fim da partida no chat", "Отправляет сообщение, когда в чате обнаружен конец игры");
        add("Przytrzymaj Left Alt i rozglądaj się bez obracania postaci", "Hold Left Alt and look around without turning your character", "Mantén Alt izq. y mira alrededor sin girar al personaje", "Linke Alt halten und umsehen, ohne die Figur zu drehen", "Maintiens Alt gauche et regarde autour sans tourner le personnage", "Segure Alt esq. e olhe ao redor sem girar o personagem", "Удерживайте Left Alt и осматривайтесь, не поворачивая персонажа");
        add("Ostrzeżenie na środku ekranu, gdy pancerz się kończy", "Center-screen warning when your armor is running out", "Aviso en el centro de la pantalla cuando la armadura se agota", "Warnung in Bildschirmmitte, wenn die Rüstung kaputtgeht", "Alerte au centre de l'écran quand l'armure est presque cassée", "Aviso no centro da tela quando a armadura está acabando", "Предупреждение в центре экрана, когда броня на исходе");
        add("Zapisz układ ekwipunku i układaj go ze skrzyni/enderchestu (przyciski EQ w oknach)", "Save an inventory layout and arrange it from a chest/ender chest (EQ buttons in windows)", "Guarda un diseño de inventario y ordénalo desde un cofre/cofre de Ender (botones EQ)", "Inventar-Layout speichern und aus Truhe/Endertruhe sortieren (EQ-Buttons)", "Enregistre une disposition d'inventaire et range depuis un coffre/coffre de l'Ender (boutons EQ)", "Salve um layout de inventário e organize a partir de um baú/baú do Ender (botões EQ)", "Сохраняйте раскладку инвентаря и расставляйте из сундука/сундука Края (кнопки EQ)");
        add("Mały przedmiot w ręce i zamach: miecz/narzędzia/wszystko", "Small held item and swing: sword/tools/everything", "Objeto pequeño en mano y golpe: espada/herramientas/todo", "Kleines Item in der Hand und Schlag: Schwert/Werkzeuge/alles", "Petit objet en main et coup : épée/outils/tout", "Item pequeno na mão e golpe: espada/ferramentas/tudo", "Маленький предмет в руке и взмах: меч/инструменты/всё");
        add("Hełm", "Helmet", "Casco", "Helm", "Casque", "Capacete", "Шлем");
        add("Napierśnik", "Chestplate", "Peto", "Brustpanzer", "Plastron", "Peitoral", "Нагрудник");
        add("Spodnie", "Leggings", "Pantalones", "Hose", "Jambières", "Calças", "Поножи");
        add("Buty", "Boots", "Botas", "Stiefel", "Bottes", "Botas", "Ботинки");
        add("! PANCERZ SIĘ KOŃCZY !", "! ARMOR RUNNING OUT !", "¡ ARMADURA AL LÍMITE !", "! RÜSTUNG GEHT KAPUTT !", "! ARMURE BIENTÔT CASSÉE !", "! ARMADURA ACABANDO !", "! БРОНЯ НА ИСХОДЕ !");
        add("! PANCERZ ZNISZCZONY !", "! ARMOR DESTROYED !", "¡ ARMADURA DESTRUIDA !", "! RÜSTUNG ZERSTÖRT !", "! ARMURE DÉTRUITE !", "! ARMADURA DESTRUÍDA !", "! БРОНЯ СЛОМАНА !");
        add("%s: %d%% wytrzymałości", "%s: %d%% durability", "%s: %d%% de durabilidad", "%s: %d%% Haltbarkeit", "%s : %d%% de durabilité", "%s: %d%% de durabilidade", "%s: %d%% прочности");
        add("%s się zepsuł", "%s broke", "%s se rompió", "%s ist kaputtgegangen", "%s s'est cassé", "%s quebrou", "Сломано: %s");
        add("%d zrzutów, %d MB", "%d screenshots, %d MB", "%d capturas, %d MB", "%d Screenshots, %d MB", "%d captures, %d Mo", "%d capturas, %d MB", "%d скриншотов, %d МБ");
        add("brak folderu zrzutów", "no screenshots folder", "no hay carpeta de capturas", "kein Screenshot-Ordner", "pas de dossier de captures", "sem pasta de capturas", "нет папки скриншотов");
        add("Screenshot Manager: użyj ponownie w ciągu 3 s, aby usunąć ostatni zrzut.", "Screenshot Manager: press again within 3 s to delete the last screenshot.", "Screenshot Manager: pulsa de nuevo en 3 s para eliminar la última captura.", "Screenshot Manager: innerhalb von 3 s erneut drücken, um den letzten Screenshot zu löschen.", "Screenshot Manager : appuie à nouveau sous 3 s pour supprimer la dernière capture.", "Screenshot Manager: pressione de novo em 3 s para excluir a última captura.", "Screenshot Manager: нажмите ещё раз в течение 3 с, чтобы удалить последний скриншот.");
        add("Brak zrzutów ekranu.", "No screenshots.", "No hay capturas.", "Keine Screenshots.", "Aucune capture.", "Nenhuma captura.", "Нет скриншотов.");
        add("Usunięto: ", "Deleted: ", "Eliminado: ", "Gelöscht: ", "Supprimé : ", "Excluído: ", "Удалено: ");
        add("Nie udało się usunąć zrzutu: ", "Could not delete screenshot: ", "No se pudo eliminar la captura: ", "Screenshot konnte nicht gelöscht werden: ", "Impossible de supprimer la capture : ", "Não foi possível excluir a captura: ", "Не удалось удалить скриншот: ");
        add("Błąd skanowania: ", "Scan error: ", "Error de escaneo: ", "Scanfehler: ", "Erreur d'analyse : ", "Erro de varredura: ", "Ошибка сканирования: ");
        add("Mod Forge/NeoForge - niekompatybilny z Fabric", "Forge/NeoForge mod - incompatible with Fabric", "Mod de Forge/NeoForge: incompatible con Fabric", "Forge/NeoForge-Mod – nicht mit Fabric kompatibel", "Mod Forge/NeoForge - incompatible avec Fabric", "Mod Forge/NeoForge - incompatível com Fabric", "Мод Forge/NeoForge — несовместим с Fabric");
        add("Brak fabric.mod.json - to nie jest mod Fabric", "Missing fabric.mod.json - not a Fabric mod", "Falta fabric.mod.json: no es un mod de Fabric", "fabric.mod.json fehlt – kein Fabric-Mod", "fabric.mod.json absent - ce n'est pas un mod Fabric", "Falta fabric.mod.json - não é um mod Fabric", "Нет fabric.mod.json — это не мод Fabric");
        add("Uszkodzony plik JAR: ", "Corrupted JAR file: ", "Archivo JAR dañado: ", "Beschädigte JAR-Datei: ", "Fichier JAR corrompu : ", "Arquivo JAR corrompido: ", "Повреждённый JAR: ");
        add("Brakuje zależności: ", "Missing dependency: ", "Falta dependencia: ", "Fehlende Abhängigkeit: ", "Dépendance manquante : ", "Dependência ausente: ", "Не хватает зависимости: ");
        add(" lub ", " or ", " o ", " oder ", " ou ", " ou ", " или ");
        add("Zła wersja ", "Wrong version of ", "Versión incorrecta de ", "Falsche Version von ", "Mauvaise version de ", "Versão incorreta de ", "Неверная версия ");
        add(": wymagana ", ": required ", ": requerida ", ": benötigt ", ": requis ", ": exigida ", ": требуется ");
        add(", jest ", ", found ", ", hay ", ", gefunden ", ", trouvé ", ", encontrada ", ", найдена ");
        add("Niekompatybilny z ", "Incompatible with ", "Incompatible con ", "Inkompatibel mit ", "Incompatible avec ", "Incompatível com ", "Несовместим с ");
        add("Możliwy konflikt z ", "Possible conflict with ", "Posible conflicto con ", "Möglicher Konflikt mit ", "Conflit possible avec ", "Possível conflito com ", "Возможен конфликт с ");
        add("Duplikat ID '", "Duplicate ID '", "ID duplicado '", "Doppelte ID '", "ID en double '", "ID duplicado '", "Дубликат ID '");
        add("' - zostaw tylko jeden plik", "' - keep only one file", "' - deja un solo archivo", "' – nur eine Datei behalten", "' - ne garde qu'un fichier", "' - mantenha só um arquivo", "' — оставьте только один файл");
        add("Mod tylko serwerowy - nie zadziała na kliencie", "Server-only mod - will not work on the client", "Mod solo de servidor: no funcionará en el cliente", "Reiner Server-Mod – funktioniert nicht im Client", "Mod serveur uniquement - ne fonctionnera pas côté client", "Mod apenas de servidor - não funcionará no cliente", "Только серверный мод — на клиенте не работает");
        add("Nie można wyłączyć samego klienta.", "You can't disable the client itself.", "No se puede desactivar el propio cliente.", "Der Client selbst kann nicht deaktiviert werden.", "Impossible de désactiver le client lui-même.", "Não é possível desativar o próprio cliente.", "Нельзя отключить сам клиент.");
        add("Plik docelowy już istnieje: ", "Target file already exists: ", "El archivo de destino ya existe: ", "Zieldatei existiert bereits: ", "Le fichier cible existe déjà : ", "O arquivo de destino já existe: ", "Целевой файл уже существует: ");
        add("Uwaga: od %s zależą: %s", "Warning: %s is required by: %s", "Aviso: %s es requerido por: %s", "Achtung: %s wird benötigt von: %s", "Attention : %s est requis par : %s", "Aviso: %s é exigido por: %s", "Внимание: %s требуется для: %s");
        add("Włączono: ", "Enabled: ", "Activado: ", "Aktiviert: ", "Activé : ", "Ativado: ", "Включено: ");
        add("Wyłączono: ", "Disabled: ", "Desactivado: ", "Deaktiviert: ", "Désactivé : ", "Desativado: ", "Отключено: ");
        add(" (restart wymagany)", " (restart required)", " (requiere reinicio)", " (Neustart nötig)", " (redémarrage requis)", " (requer reinício)", " (нужен перезапуск)");
        add("Nie udało się zmienić pliku (może być zablokowany przez grę): ", "Could not change the file (the game may have locked it): ", "No se pudo cambiar el archivo (puede estar bloqueado por el juego): ", "Datei konnte nicht geändert werden (evtl. vom Spiel gesperrt): ", "Impossible de modifier le fichier (peut-être verrouillé par le jeu) : ", "Não foi possível alterar o arquivo (pode estar bloqueado pelo jogo): ", "Не удалось изменить файл (возможно, он заблокирован игрой): ");
        add("Nie można usunąć samego klienta.", "You can't delete the client itself.", "No se puede eliminar el propio cliente.", "Der Client selbst kann nicht gelöscht werden.", "Impossible de supprimer le client lui-même.", "Não é possível excluir o próprio cliente.", "Нельзя удалить сам клиент.");
        add("Nie udało się usunąć (plik zablokowany?). Najpierw wyłącz mod i zamknij grę: ", "Could not delete (file locked?). Disable the mod and close the game first: ", "No se pudo eliminar (¿archivo bloqueado?). Desactiva el mod y cierra el juego: ", "Löschen fehlgeschlagen (Datei gesperrt?). Mod deaktivieren und Spiel schließen: ", "Suppression impossible (fichier verrouillé ?). Désactive le mod et ferme le jeu : ", "Não foi possível excluir (arquivo bloqueado?). Desative o mod e feche o jogo: ", "Не удалось удалить (файл заблокирован?). Отключите мод и закройте игру: ");
        add("To nie jest plik .jar: ", "Not a .jar file: ", "No es un archivo .jar: ", "Keine .jar-Datei: ", "Ce n'est pas un fichier .jar : ", "Não é um arquivo .jar: ", "Это не .jar: ");
        add("Odrzucono ", "Rejected ", "Rechazado ", "Abgelehnt ", "Rejeté ", "Rejeitado ", "Отклонено ");
        add("Już istnieje: ", "Already exists: ", "Ya existe: ", "Existiert bereits: ", "Existe déjà : ", "Já existe: ", "Уже существует: ");
        add("Zainstalowano: ", "Installed: ", "Instalado: ", "Installiert: ", "Installé : ", "Instalado: ", "Установлено: ");
        add("Błąd instalacji: ", "Install error: ", "Error de instalación: ", "Installationsfehler: ", "Erreur d'installation : ", "Erro de instalação: ", "Ошибка установки: ");
        add("EQ: zapisz", "EQ: save", "EQ: guardar", "EQ: speichern", "EQ : enreg.", "EQ: salvar", "EQ: сохр.");
        add("EQ: ułóż", "EQ: arrange", "EQ: ordenar", "EQ: sortieren", "EQ : ranger", "EQ: organizar", "EQ: расст.");
        add("Przerwano: zamknięto okno.", "Stopped: window closed.", "Detenido: ventana cerrada.", "Abgebrochen: Fenster geschlossen.", "Interrompu : fenêtre fermée.", "Interrompido: janela fechada.", "Прервано: окно закрыто.");
        add("Układ ", "Layout ", "Diseño ", "Layout ", "Disposition ", "Layout ", "Раскладка ");
        add("Zapisano ekwipunek jako: ", "Inventory saved as: ", "Inventario guardado como: ", "Inventar gespeichert als: ", "Inventaire enregistré sous : ", "Inventário salvo como: ", "Инвентарь сохранён как: ");
        add("Zaktualizowano układ: ", "Layout updated: ", "Diseño actualizado: ", "Layout aktualisiert: ", "Disposition mise à jour : ", "Layout atualizado: ", "Раскладка обновлена: ");
        add("Brak zapisanego układu - najpierw kliknij 'EQ: zapisz'.", "No saved layout - click 'EQ: save' first.", "No hay diseño guardado: pulsa primero 'EQ: guardar'.", "Kein gespeichertes Layout – zuerst 'EQ: speichern' klicken.", "Aucune disposition enregistrée - clique d'abord sur 'EQ : enreg.'.", "Nenhum layout salvo - clique primeiro em 'EQ: salvar'.", "Нет сохранённой раскладки — сначала нажмите 'EQ: сохр.'.");
        add("Odłóż przedmiot z kursora i spróbuj ponownie.", "Put the cursor item down and try again.", "Suelta el objeto del cursor e inténtalo de nuevo.", "Lege das Item vom Cursor ab und versuche es erneut.", "Repose l'objet du curseur et réessaie.", "Solte o item do cursor e tente novamente.", "Положите предмет с курсора и повторите.");
        add("Układam ekwipunek: ", "Arranging inventory: ", "Ordenando inventario: ", "Inventar wird sortiert: ", "Rangement de l'inventaire : ", "Organizando inventário: ", "Расстановка инвентаря: ");
        add("Ekwipunek ułożony.", "Inventory arranged.", "Inventario ordenado.", "Inventar sortiert.", "Inventaire rangé.", "Inventário organizado.", "Инвентарь расставлен.");
        add("Ułożone. Brakuje: ", "Arranged. Missing: ", "Ordenado. Faltan: ", "Sortiert. Es fehlen: ", "Rangé. Manquants : ", "Organizado. Faltando: ", "Расставлено. Не хватает: ");
        add("Przerwano: limit operacji.", "Stopped: operation limit reached.", "Detenido: límite de operaciones.", "Abgebrochen: Aktionslimit erreicht.", "Interrompu : limite d'opérations.", "Interrompido: limite de operações.", "Прервано: лимит операций.");
        add("WYDAJNOŚĆ", "PERFORMANCE", "RENDIMIENTO", "LEISTUNG", "PERFORMANCES", "DESEMPENHO", "ПРОИЗВОДИТЕЛЬНОСТЬ");
        add("Preset grafiki", "Graphics preset", "Preajuste gráfico", "Grafik-Preset", "Préréglage graphique", "Predefinição gráfica", "Пресет графики");
        add("Wydajność", "Performance", "Rendimiento", "Leistung", "Performances", "Desempenho", "Производительность");
        add("Zbalansowany", "Balanced", "Equilibrado", "Ausgewogen", "Équilibré", "Equilibrado", "Баланс");
        add("Jakość", "Quality", "Calidad", "Qualität", "Qualité", "Qualidade", "Качество");
        add("Zastosuj preset", "Apply preset", "Aplicar preajuste", "Preset anwenden", "Appliquer le préréglage", "Aplicar predefinição", "Применить пресет");
        add("Przywróć poprzednie ustawienia", "Restore previous settings", "Restaurar ajustes anteriores", "Vorherige Einstellungen wiederherstellen", "Rétablir les réglages précédents", "Restaurar ajustes anteriores", "Вернуть прежние настройки");
        add("Ogranicz FPS, gdy okno jest w tle", "Limit FPS when the window is in the background", "Limitar FPS con la ventana en segundo plano", "FPS begrenzen, wenn das Fenster im Hintergrund ist", "Limiter les FPS en arrière-plan", "Limitar FPS com a janela em segundo plano", "Ограничивать FPS, когда окно в фоне");
        add("Preset zmienia zasięg renderowania, cząsteczki, chmury i cienie. Poprzednie ustawienia są zapisywane.", "A preset changes render distance, particles, clouds and shadows. Your previous settings are saved.", "El preajuste cambia distancia de renderizado, partículas, nubes y sombras. Tus ajustes anteriores se guardan.", "Ein Preset ändert Sichtweite, Partikel, Wolken und Schatten. Deine bisherigen Einstellungen werden gespeichert.", "Un préréglage modifie la distance d'affichage, les particules, les nuages et les ombres. Tes réglages précédents sont conservés.", "Uma predefinição muda distância de renderização, partículas, nuvens e sombras. Seus ajustes anteriores são salvos.", "Пресет меняет дальность прорисовки, частицы, облака и тени. Прежние настройки сохраняются.");
        add("Zalecane mody wydajnościowe (przeciągnij .jar na okno w MODS):", "Recommended performance mods (drop the .jar onto the window in MODS):", "Mods de rendimiento recomendados (arrastra el .jar a la ventana en MODS):", "Empfohlene Performance-Mods (.jar im Tab MODS aufs Fenster ziehen):", "Mods de performance recommandés (glisse le .jar sur la fenêtre dans MODS) :", "Mods de desempenho recomendados (arraste o .jar para a janela em MODS):", "Рекомендуемые моды для производительности (перетащите .jar в окно во вкладке MODS):");
        add("wykryty", "detected", "detectado", "erkannt", "détecté", "detectado", "найден");
        add("brak", "missing", "falta", "fehlt", "absent", "ausente", "нет");
        add("Zastosowano preset: ", "Preset applied: ", "Preajuste aplicado: ", "Preset angewendet: ", "Préréglage appliqué : ", "Predefinição aplicada: ", "Пресет применён: ");
        add("Przywrócono poprzednie ustawienia.", "Previous settings restored.", "Ajustes anteriores restaurados.", "Vorherige Einstellungen wiederhergestellt.", "Réglages précédents rétablis.", "Ajustes anteriores restaurados.", "Прежние настройки восстановлены.");
        add("Brak zapisanych poprzednich ustawień.", "No previous settings saved.", "No hay ajustes anteriores guardados.", "Keine vorherigen Einstellungen gespeichert.", "Aucun réglage précédent enregistré.", "Nenhum ajuste anterior salvo.", "Нет сохранённых прежних настроек.");
        add("Limit FPS w tle i presety grafiki (Settings → WYDAJNOŚĆ)", "Background FPS limit and graphics presets (Settings → PERFORMANCE)", "Límite de FPS en segundo plano y preajustes gráficos (Ajustes → RENDIMIENTO)", "FPS-Limit im Hintergrund und Grafik-Presets (Optionen → LEISTUNG)", "Limite de FPS en arrière-plan et préréglages graphiques (Options → PERFORMANCES)", "Limite de FPS em segundo plano e predefinições gráficas (Ajustes → DESEMPENHO)", "Лимит FPS в фоне и пресеты графики (настройки → ПРОИЗВОДИТЕЛЬНОСТЬ)");
        add("LOW FIRE (niski ogień)", "LOW FIRE (reduced fire overlay)", "LOW FIRE (fuego bajo)", "LOW FIRE (niedriges Feuer)", "LOW FIRE (feu bas)", "LOW FIRE (fogo baixo)", "LOW FIRE (низкий огонь)");
        add("Obniżenie ognia", "Fire lowering", "Descenso del fuego", "Feuer absenken", "Abaissement du feu", "Abaixar o fogo", "Опускание огня");
        add("Obniża ogień na ekranie, żeby mniej zasłaniał widok. Włącz moduł Low Fire w MODS.", "Lowers the on-screen fire so it blocks less of your view. Enable the Low Fire module in MODS.", "Baja el fuego en pantalla para que tape menos la vista. Activa el módulo Low Fire en MODS.", "Senkt das Feuer auf dem Bildschirm ab, damit es weniger Sicht verdeckt. Modul Low Fire unter MODS aktivieren.", "Abaisse le feu à l'écran pour qu'il gêne moins la vue. Active le module Low Fire dans MODS.", "Abaixa o fogo na tela para tapar menos a visão. Ative o módulo Low Fire em MODS.", "Опускает огонь на экране, чтобы он меньше закрывал обзор. Включите модуль Low Fire во вкладке MODS.");
        add("Niski ogień: ogień na ekranie zasłania mniej widoku", "Low fire: the on-screen fire blocks less of your view", "Fuego bajo: el fuego en pantalla tapa menos la vista", "Niedriges Feuer: das Feuer verdeckt weniger Sicht", "Feu bas : le feu à l'écran gêne moins la vue", "Fogo baixo: o fogo na tela tapa menos a visão", "Низкий огонь: огонь на экране меньше закрывает обзор");
        add("Facing: ", "Facing: ", "Dirección: ", "Blick: ", "Direction : ", "Direção: ", "Направление: ");
        add("Biome: ", "Biome: ", "Bioma: ", "Biom: ", "Biome : ", "Bioma: ", "Биом: ");
        add("World: ", "World: ", "Mundo: ", "Welt: ", "Monde : ", "Mundo: ", "Мир: ");
        add("local", "local", "local", "lokal", "local", "local", "локально");
    }
}
