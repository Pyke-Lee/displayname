package kr.pyke.displayname.mixin.server;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.brigadier.StringReader;
import kr.pyke.displayname.DisplayName;
import kr.pyke.displayname.data.DisplayNameData;
import kr.pyke.displayname.util.Utils;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EntitySelectorParser.class)
public class EntitySelectorParserMixin {
    // 한글 등 영문이 아닌 닉네임도 따옴표 없이 읽는다 (따옴표 입력은 기존과 동일)
    @WrapOperation(method = "parseNameOrUUID", at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/StringReader;readString()Ljava/lang/String;", remap = false))
    private String readUnquotedDisplayName(StringReader reader, Operation<String> original) {
        if (!reader.canRead() || StringReader.isQuotedStringStart(reader.peek())) { return original.call(reader); }

        int start = reader.getCursor();
        while (reader.canRead() && Utils.isAllowedInUnquotedName(reader.peek())) { reader.skip(); }

        return reader.getString().substring(start, reader.getCursor());
    }

    @ModifyVariable(method = "parseNameOrUUID", at = @At("STORE"), name = "name")
    private String replaceDisplayNameWithRealName(String name) {
        if (null == name || name.isEmpty()) { return ""; }
        if (DisplayName.SERVER_INSTANCE == null) { return name; }

        return DisplayNameData.getServerState(DisplayName.SERVER_INSTANCE).getRealName(name);
    }
}