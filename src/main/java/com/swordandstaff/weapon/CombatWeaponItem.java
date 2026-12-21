package com.swordandstaff.weapon;

import com.swordandstaff.skill.SkillDefinition;
import com.swordandstaff.skill.SkillRegistry;
import com.swordandstaff.skill.SkillSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public abstract class CombatWeaponItem extends Item {
    private final WeaponDefinition definition;

    protected CombatWeaponItem(WeaponDefinition definition, Settings settings) {
        super(settings.maxCount(1));
        this.definition = definition;
    }

    public WeaponDefinition getDefinition() {
        return definition;
    }

    public SkillDefinition getSkill(SkillSlot slot) {
        int idx = slot.getIndex();
        if (idx < 0 || idx >= definition.skillIds().size()) return null;
        return SkillRegistry.get(definition.skillIds().get(idx));
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.swordandstaff.element", definition.element().getDisplayName())
                .formatted(Formatting.AQUA));
        tooltip.add(Text.translatable("tooltip.swordandstaff.style", definition.styleLabel())
                .formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("tooltip.swordandstaff.m1_combo", definition.comboLength())
                .formatted(Formatting.GOLD));
        tooltip.add(Text.translatable("tooltip.swordandstaff.skills_hint")
                .formatted(Formatting.DARK_GRAY));
        super.appendTooltip(stack, context, tooltip, type);
    }
}
