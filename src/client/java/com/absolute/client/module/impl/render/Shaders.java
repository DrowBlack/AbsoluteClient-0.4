package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.Formatting;

public class Shaders extends Module {
    
    private final ModeSetting mode = new ModeSetting("Mode", "Glow", "Glow");
    private final ColorSetting color = new ColorSetting("Color", 0xFF00FF00);
    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting friends = new BooleanSetting("Friends", true);
    private final BooleanSetting crystals = new BooleanSetting("Crystals", true);
    private final BooleanSetting monsters = new BooleanSetting("Monsters", false);
    private final BooleanSetting creatures = new BooleanSetting("Creatures", false);

    public Shaders() {
        super("Shaders", "Applies shader effects (Glow) to entities.", Category.RENDER, 0);
        addSetting(mode);
        addSetting(color);
        addSetting(players);
        addSetting(friends);
        addSetting(crystals);
        addSetting(monsters);
        addSetting(creatures);
    }
    
    @Override
    public void onTick() {
        if (mc.world == null) return;
        
        Scoreboard scoreboard = mc.world.getScoreboard();
        Formatting formatting = getFormattingFromColor(color.getValue());
        String teamName = "ACE_" + formatting.name();
        Team team = scoreboard.getTeam(teamName);
        
        if (team == null) {
            team = scoreboard.addTeam(teamName);
            team.setColor(formatting);
        }

        for (Entity entity : mc.world.getEntities()) {
            boolean shouldGlow = false;
            
            if (entity instanceof PlayerEntity) {
                 if (mc.player != entity && players.getValue()) shouldGlow = true;
            } else if (entity instanceof EndCrystalEntity && crystals.getValue()) {
                shouldGlow = true;
            } else if (entity instanceof HostileEntity && monsters.getValue()) {
                shouldGlow = true;
            } else if (entity instanceof PassiveEntity && creatures.getValue()) {
                shouldGlow = true;
            }
            
            if (shouldGlow) {
                if (!entity.isGlowing()) {
                    entity.setGlowing(true);
                }
                // Assign to team for color
                String entityName = entity.getNameForScoreboard();
                
                // Check if already on this team
                if (scoreboard.getScoreHolderTeam(entityName) != team) {
                     scoreboard.addScoreHolderToTeam(entityName, team);
                }
            } else {
                if (entity.isGlowing() && !entity.equals(mc.player)) { 
                    entity.setGlowing(false);
                }
                // Ideally remove from team, but for now we just disable glow
            }
        }
    }

    private Formatting getFormattingFromColor(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        
        if (r > 200 && g < 100 && b < 100) return Formatting.RED;
        if (g > 200 && r < 100 && b < 100) return Formatting.GREEN;
        if (b > 200 && r < 100 && g < 100) return Formatting.BLUE;
        if (r > 200 && g > 200 && b < 100) return Formatting.YELLOW;
        if (r > 200 && b > 200 && g < 100) return Formatting.LIGHT_PURPLE;
        if (g > 200 && b > 200 && r < 100) return Formatting.AQUA;
        if (r > 200 && g > 200 && b > 200) return Formatting.WHITE;
        
        return Formatting.WHITE; 
    }
    
    @Override
    public void onDisable() {
        if (mc.world == null) return;
        for (Entity entity : mc.world.getEntities()) {
            if (entity.isGlowing() && !entity.equals(mc.player)) {
                entity.setGlowing(false);
            }
        }
    }
}
