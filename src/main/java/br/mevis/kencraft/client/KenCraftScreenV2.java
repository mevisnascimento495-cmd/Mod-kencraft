package br.mevis.kencraft.client;

import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.data.PlayerData;
import br.mevis.kencraft.data.Race;
import br.mevis.kencraft.data.SpiritualState;
import br.mevis.kencraft.data.StoryProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Main KenCraft menu. This pass changes presentation and layout while
 * preserving the existing commands, requirements, and player-data fields.
 */
public final class KenCraftScreenV2 extends Screen {
    private static final int BASE_WIDTH = 500;
    private static final int BASE_HEIGHT = 330;
    private static final int SIDEBAR_WIDTH = 112;

    private static final int BACKGROUND = 0xF20A1019;
    private static final int PANEL = 0xFF141E2A;
    private static final int PANEL_LIGHT = 0xFF1C2A39;
    private static final int PANEL_DARK = 0xFF101923;
    private static final int ACCENT = 0xFF55D6C2;
    private static final int TEXT = 0xFFF1F5F9;
    private static final int MUTED = 0xFF9AAABA;
    private static final int WARNING = 0xFFFFC078;

    private int left;
    private int top;
    private int menuWidth;
    private int menuHeight;
    private int contentLeft;
    private int contentWidth;
    private int tab;
    private int shopChoice;

    public KenCraftScreenV2() {
        super(Component.literal("KenCraft"));
    }

    @Override
    protected void init() {
        super.init();
        menuWidth = Math.min(BASE_WIDTH, Math.max(300, width - 20));
        menuHeight = Math.min(BASE_HEIGHT, Math.max(240, height - 20));
        left = (width - menuWidth) / 2;
        top = (height - menuHeight) / 2;
        contentLeft = left + SIDEBAR_WIDTH + 18;
        contentWidth = menuWidth - SIDEBAR_WIDTH - 36;

        int navX = left + 10;
        int navWidth = SIDEBAR_WIDTH - 20;
        int navY = top + 82;
        int navHeight = 25;
        int navGap = 7;
        addNavButton("STATUS", 0, navX, navY, navWidth, navHeight);
        addNavButton("JIO", 1, navX, navY + navHeight + navGap, navWidth, navHeight);
        addNavButton("KIKAN", 2, navX, navY + (navHeight + navGap) * 2, navWidth, navHeight);
        addNavButton("LOJA", 3, navX, navY + (navHeight + navGap) * 3, navWidth, navHeight);

        switch (tab) {
            case 0 -> initStatus();
            case 1 -> initJio();
            case 2 -> initKikan();
            case 3 -> initPointShop();
        }

        addRenderableWidget(Button.builder(Component.literal("×"), b -> onClose())
                .bounds(left + menuWidth - 31, top + 10, 21, 21).build());
    }

    private void addNavButton(String label, int targetTab, int x, int y, int w, int h) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> {
            tab = targetTab;
            if (targetTab == 3) shopChoice = 0;
            rebuildWidgets();
        }).bounds(x, y, w, h).build());
    }

    private void initStatus() {
        PlayerData d = data();
        String[] attrs = d.race() == Race.RINKA
                ? new String[]{"strength", "defense", "intelligence", "speed", "genetics"}
                : new String[]{"strength", "life", "perception", "spiritual", "speed"};
        int maxStatus = statusLimit();
        int rowY = top + 119;
        for (String attr : attrs) {
            int value = valueOf(d, attr);
            boolean mental = attr.equals("intelligence") || attr.equals("perception") || attr.equals("spiritual");
            int xp = mental ? d.mentalXp() : d.physicalXp();
            int cost = PlayerData.statusPointCost(value);
            Button plus = Button.builder(Component.literal("+"),
                    b -> command("kencraft status add " + attr))
                    .bounds(contentLeft + contentWidth - 34, rowY - 4, 25, 20).build();
            plus.active = xp >= cost && value < maxStatus;
            addRenderableWidget(plus);
            rowY += 27;
        }
    }

    private void initJio() {
        PlayerData d = data();
        String technique = PlayerData.normalizeTechnique(d.jioTechnique());
        boolean canJio = d.race() == Race.HUMAN || d.race() == Race.HYBRID || d.race() == Race.JASHIN;
        if (canJio && "NONE".equals(technique)
                && (d.race() != Race.HUMAN || d.arfClass() >= 4)) {
            addRenderableWidget(Button.builder(Component.literal("GIRAR TÉCNICA JIO"),
                    b -> command("kencraftjio roll"))
                    .bounds(contentLeft + 8, top + 246, Math.max(130, contentWidth - 16), 22).build());
        }
        if (canJio && !"NONE".equals(technique)) {
            SpiritualState state = Minecraft.getInstance().player.getData(ModAttachments.SPIRITUAL_STATE);
            boolean classReady = d.race() != Race.HUMAN || d.arfClass() >= 2;
            String label = state.isSujo() ? "DESATIVAR SUJO"
                    : (classReady ? "ATIVAR ESTADO SUJO" : "SUJO — SEGUNDA CLASSE");
            Button button = Button.builder(Component.literal(label),
                    b -> command("kencraftjio sujo"))
                    .bounds(contentLeft + 8, top + 246, Math.max(130, contentWidth - 16), 22).build();
            button.active = classReady || state.isSujo();
            addRenderableWidget(button);
        }
    }

    private void initKikan() {
        PlayerData d = data();
        if (d.canUseKikan() && "NONE".equals(d.kikanType())) {
            Button random = Button.builder(Component.literal("ALEATÓRIO"),
                    b -> command("kencraft kikan random"))
                    .bounds(contentLeft + 8, top + 246, Math.max(130, contentWidth - 16), 22).build();
            random.active = d.race() != Race.RINKA || !"NONE".equalsIgnoreCase(d.rinkaClass());
            addRenderableWidget(random);
        }
    }

    private void initPointShop() {
        PlayerData d = data();
        boolean humanShop = d.race() == Race.HUMAN || d.race() == Race.HYBRID || d.race() == Race.JASHIN;
        boolean rinkaShop = d.race() == Race.RINKA || d.race() == Race.HYBRID;
        boolean hasJioTechnique = !"NONE".equals(PlayerData.normalizeTechnique(d.jioTechnique()));
        boolean hasKikan = d.kikanType() != null && !d.kikanType().isBlank()
                && !"NONE".equalsIgnoreCase(d.kikanType());
        if ((shopChoice == 1 && (!humanShop || !hasJioTechnique))
                || (shopChoice == 2 && (!rinkaShop || !hasKikan))) shopChoice = 0;

        int buttonWidth = Math.max(120, contentWidth - 16);
        int buttonX = contentLeft + 8;
        if (shopChoice == 0) {
            if (humanShop) {
                Button human = Button.builder(Component.literal("HUMANO — 100 XP MENTAL"),
                        b -> { shopChoice = 1; rebuildWidgets(); })
                        .bounds(buttonX, top + 166, buttonWidth, 25).build();
                human.active = hasJioTechnique && d.mentalXp() >= 100;
                addRenderableWidget(human);
            }
            if (rinkaShop) {
                Button rinka = Button.builder(Component.literal("RINKA — 100 XP FÍSICA"),
                        b -> { shopChoice = 2; rebuildWidgets(); })
                        .bounds(buttonX, top + (humanShop ? 199 : 166), buttonWidth, 25).build();
                rinka.active = hasKikan && d.physicalXp() >= 100;
                addRenderableWidget(rinka);
            }
        } else {
            String label = shopChoice == 1
                    ? "Reset de Técnica Jio — 100 XP Mental"
                    : "Reset de Kikan — 100 XP Física";
            String command = shopChoice == 1 ? "kencraft loja pontos humano" : "kencraft loja pontos rinka";
            Button purchase = Button.builder(Component.literal(label),
                    b -> { chat(command); onClose(); })
                    .bounds(buttonX, top + 166, buttonWidth, 29).build();
            purchase.active = shopChoice == 1
                    ? hasJioTechnique && d.mentalXp() >= 100
                    : hasKikan && d.physicalXp() >= 100;
            addRenderableWidget(purchase);
            addRenderableWidget(Button.builder(Component.literal("VOLTAR"),
                    b -> { shopChoice = 0; rebuildWidgets(); })
                    .bounds(buttonX, top + 204, buttonWidth, 22).build());
        }
    }

    private void command(String command) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.connection != null) {
            mc.player.connection.sendCommand(command);
        }
    }

    private void chat(String message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.connection != null) {
            mc.player.connection.sendChat(message);
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xB9000000);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);

        graphics.fill(left, top, left + menuWidth, top + menuHeight, BACKGROUND);
        graphics.fill(left + 1, top + 1, left + menuWidth - 1, top + menuHeight - 1, PANEL);
        graphics.fill(left + 1, top + 1, left + SIDEBAR_WIDTH, top + menuHeight - 1, PANEL_DARK);
        graphics.fill(left + SIDEBAR_WIDTH, top + 1, left + SIDEBAR_WIDTH + 1, top + menuHeight - 1, 0xFF304354);

        // Brand area
        graphics.fill(left + 10, top + 12, left + SIDEBAR_WIDTH - 10, top + 62, PANEL_LIGHT);
        graphics.fill(left + 10, top + 12, left + 13, top + 62, ACCENT);
        graphics.drawString(font, Component.literal("KENCRAFT"), left + 21, top + 23, TEXT);
        graphics.drawString(font, Component.literal("MAIN SYSTEM"), left + 21, top + 39, MUTED);

        // Selected navigation marker
        int selectedY = top + 82 + tab * 32;
        graphics.fill(left + 5, selectedY + 2, left + 8, selectedY + 23, ACCENT);

        PlayerData d = data();
        graphics.drawString(font, Component.literal("MENU PRINCIPAL"), contentLeft + 4, top + 17, ACCENT);
        graphics.drawString(font, Component.literal("Painel do jogador"), contentLeft + 4, top + 33, MUTED);
        graphics.fill(contentLeft, top + 54, left + menuWidth - 12, top + 55, 0xFF304354);

        String race = "Raça: " + raceName(d.race());
        int raceWidth = font.width(race);
        graphics.fill(left + menuWidth - raceWidth - 32, top + 30,
                left + menuWidth - 12, top + 48, PANEL_LIGHT);
        graphics.drawString(font, Component.literal(race),
                left + menuWidth - raceWidth - 22, top + 35, TEXT);

        switch (tab) {
            case 0 -> renderStatus(graphics, d);
            case 1 -> renderJio(graphics, d);
            case 2 -> renderKikan(graphics, d);
            case 3 -> renderPointShop(graphics);
        }

        graphics.drawString(font, Component.literal("KENCRAFT  •  MENU [R]"),
                left + 13, top + menuHeight - 17, 0xFF718395);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderSectionTitle(GuiGraphics g, String title, String subtitle) {
        g.drawString(font, Component.literal(title), contentLeft + 8, top + 72, TEXT);
        g.drawString(font, Component.literal(subtitle), contentLeft + 8, top + 88, MUTED);
        g.fill(contentLeft + 8, top + 105, left + menuWidth - 16, top + 106, 0xFF304354);
    }

    private void renderStatus(GuiGraphics g, PlayerData d) {
        renderSectionTitle(g, "ATRIBUTOS", "Distribua pontos de evolução. Limite atual: " + statusLimit() + ".");
        String[] names = d.race() == Race.RINKA
                ? new String[]{"Força", "Defesa / Resistência", "Inteligência", "Velocidade", "Genética"}
                : new String[]{"Força", "Vida", "Percepção", "Desenv. espiritual", "Velocidade"};
        String[] attrs = d.race() == Race.RINKA
                ? new String[]{"strength", "defense", "intelligence", "speed", "genetics"}
                : new String[]{"strength", "life", "perception", "spiritual", "speed"};
        int y = top + 121;
        for (int i = 0; i < names.length; i++) {
            int value = valueOf(d, attrs[i]);
            int rowTop = y - 6;
            g.fill(contentLeft + 6, rowTop, left + menuWidth - 14, rowTop + 23, PANEL_LIGHT);
            g.drawString(font, Component.literal(names[i]), contentLeft + 13, y, TEXT);
            g.drawString(font, Component.literal("Próximo ponto: " + PlayerData.statusPointCost(value) + " XP"),
                    contentLeft + 13, y + 10, MUTED);
            String valueText = value + "/" + statusLimit();
            g.drawString(font, Component.literal(valueText),
                    contentLeft + contentWidth - font.width(valueText) - 48, y, ACCENT);
            y += 27;
        }
        g.drawString(font, Component.literal("XP Mental: " + d.mentalXp()),
                contentLeft + 8, top + menuHeight - 47, 0xFFB9C8D6);
        g.drawString(font, Component.literal("XP Física: " + d.physicalXp()),
                contentLeft + 8, top + menuHeight - 32, 0xFFB9C8D6);
    }

    private void renderJio(GuiGraphics g, PlayerData d) {
        renderSectionTitle(g, "SISTEMA JIO", "Técnica, energia e estado espiritual.");
        boolean canJio = d.race() == Race.HUMAN || d.race() == Race.HYBRID || d.race() == Race.JASHIN;
        if (!canJio) {
            g.drawString(font, Component.literal("Esta raça não possui acesso ao Jio."),
                    contentLeft + 10, top + 130, TEXT);
            return;
        }
        if (d.race() == Race.HUMAN && d.arfClass() < 4) {
            g.drawString(font, Component.literal("Requisito: Investigador de Quarta Classe ou superior."),
                    contentLeft + 10, top + 130, TEXT);
            return;
        }
        String technique = PlayerData.normalizeTechnique(d.jioTechnique());
        int maxJio = d.maxJio();
        drawInfoRow(g, "Jio disponível", d.jio() + "/" + maxJio, top + 126);
        drawInfoRow(g, "Técnica", prettyJio(technique), top + 155);
        drawInfoRow(g, "Habilidade equipada", (d.jioAbilitySlot() + 1) + "/3", top + 184);
        g.drawString(font, Component.literal("F: usar habilidade   •   G: trocar habilidade"),
                contentLeft + 10, top + 218, MUTED);
        if (!"NONE".equals(technique)) {
            SpiritualState state = Minecraft.getInstance().player.getData(ModAttachments.SPIRITUAL_STATE);
            g.drawString(font, Component.literal("Estado espiritual: " + (state.isSujo() ? "SUJO" : "NORMAL")),
                    contentLeft + 10, top + 233, WARNING);
        } else {
            g.drawString(font, Component.literal("Você ainda não possui uma técnica Jio."),
                    contentLeft + 10, top + 233, WARNING);
        }
    }

    private void renderKikan(GuiGraphics g, PlayerData d) {
        renderSectionTitle(g, "SISTEMA KIKAN", "Informações biológicas e evolução Rinka.");
        if (d.race() != Race.RINKA && d.race() != Race.HYBRID) {
            g.drawString(font, Component.literal("Kikan não está disponível para esta raça."),
                    contentLeft + 10, top + 130, TEXT);
            return;
        }
        drawInfoRow(g, "Classe Rinka", d.rinkaClass(), top + 130);
        drawInfoRow(g, "Jinsuikaku", String.valueOf(d.jinsuikakuConsumed()), top + 160);
        drawInfoRow(g, "Kikan", prettyKikan(d.kikanType()), top + 190);
        if (d.race() == Race.RINKA && "NONE".equalsIgnoreCase(d.rinkaClass())) {
            g.drawString(font, Component.literal("Requisito: avançar na progressão Rinka."),
                    contentLeft + 10, top + 222, WARNING);
        } else if ("NONE".equals(d.kikanType())) {
            g.drawString(font, Component.literal("Use ALEATÓRIO para obter sua Kikan."),
                    contentLeft + 10, top + 222, WARNING);
        } else {
            g.drawString(font, Component.literal("Z / C: usar habilidades Kikan."),
                    contentLeft + 10, top + 222, MUTED);
        }
    }

    private void renderPointShop(GuiGraphics g) {
        renderSectionTitle(g, "LOJA DE PONTOS", "Serviços de redefinição de habilidades.");
        PlayerData d = data();
        if (shopChoice == 0) {
            g.drawString(font, Component.literal("Escolha um serviço disponível para sua raça:"),
                    contentLeft + 10, top + 135, TEXT);
            g.drawString(font, Component.literal("XP Mental: " + d.mentalXp()),
                    contentLeft + 10, top + 235, MUTED);
            g.drawString(font, Component.literal("XP Física: " + d.physicalXp()),
                    contentLeft + 10, top + 250, MUTED);
        } else if (shopChoice == 1) {
            g.drawString(font, Component.literal("LOJA HUMANA"),
                    contentLeft + 10, top + 135, TEXT);
            g.drawString(font, Component.literal("Redefinir Técnica Jio custa 100 XP Mental."),
                    contentLeft + 10, top + 151, MUTED);
            g.drawString(font, Component.literal("Seu saldo: " + d.mentalXp() + " XP Mental."),
                    contentLeft + 10, top + 169, ACCENT);
        } else {
            g.drawString(font, Component.literal("LOJA RINKA"),
                    contentLeft + 10, top + 135, TEXT);
            g.drawString(font, Component.literal("Redefinir Kikan custa 100 XP Física."),
                    contentLeft + 10, top + 151, MUTED);
            g.drawString(font, Component.literal("Seu saldo: " + d.physicalXp() + " XP Física."),
                    contentLeft + 10, top + 169, ACCENT);
        }
    }

    private void drawInfoRow(GuiGraphics g, String label, String value, int y) {
        g.fill(contentLeft + 6, y - 6, left + menuWidth - 14, y + 17, PANEL_LIGHT);
        g.drawString(font, Component.literal(label), contentLeft + 13, y, MUTED);
        int valueX = left + menuWidth - 24 - font.width(value);
        g.drawString(font, Component.literal(value), Math.max(contentLeft + 120, valueX), y, ACCENT);
    }

    private int valueOf(PlayerData d, String attr) {
        return switch (attr) {
            case "strength" -> d.strength();
            case "defense" -> d.defense();
            case "intelligence" -> d.intelligence();
            case "speed" -> d.speed();
            case "genetics" -> d.genetics();
            case "perception" -> d.perception();
            case "spiritual" -> d.spiritualDevelopment();
            case "life" -> d.life();
            default -> 1;
        };
    }

    private int statusLimit() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return 20;
        StoryProgress progress = mc.player.getData(ModAttachments.STORY_PROGRESS);
        return progress.stage() >= 2 ? PlayerData.MAX_STATUS : 20;
    }

    private PlayerData data() {
        return Minecraft.getInstance().player == null
                ? PlayerData.DEFAULT
                : Minecraft.getInstance().player.getData(ModAttachments.PLAYER_DATA);
    }

    private String raceName(Race race) {
        return switch (race) {
            case RINKA -> "Rinka";
            case HUMAN -> "Humano";
            case HYBRID -> "Híbrido";
            case JASHIN -> "Jashin";
            default -> "Sem raça";
        };
    }

    private String prettyKikan(String type) {
        return switch (type) {
            case "CROCODILE_TAIL" -> "Cauda de crocodilo";
            case "TENTACLE" -> "Tentáculo";
            case "SCORPION_TAIL" -> "Cauda de escorpião";
            case "BUTTERFLY_TENTACLE" -> "Borboleta";
            case "LIZARD_CROCODILE_TAIL" -> "Lagarto";
            default -> "Nenhuma";
        };
    }

    private String prettyJio(String technique) {
        return switch (technique) {
            case "Seishin dan" -> "Seishin dan";
            case "Hakai satsu Totetsu: Seimei kui" -> "Hakai satsu Totetsu: Seimei kui";
            case "Kata kyoka" -> "Kata kyoka";
            case "The Paradise" -> "The Paradise";
            case "The King of Lies" -> "The King of Lies";
            default -> "Nenhuma";
        };
    }
}
