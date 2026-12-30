package org.valkyrienskies.mod.mixin.feature.structure_template;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(StructureTemplate.class)
public interface StructureTemplateInvoker {
    @Invoker("<init>")
    static StructureTemplate vs$create() {
        throw new AssertionError();
    }
}
