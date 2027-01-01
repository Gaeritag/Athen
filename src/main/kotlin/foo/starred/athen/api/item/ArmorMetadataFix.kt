package foo.starred.athen.api.item

import foo.starred.athen.api.location.LocationAPI
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.api.item.extension.get
import foo.starred.kontext.api.item.resolver.impl.GenericKontextItemDataResolver
import net.minecraft.core.component.DataComponents
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack

object ArmorMetadataFix {
    @JvmStatic
    fun preserve(player: Player, existing: ItemStack, incoming: ItemStack) {
        if (!LocationAPI.skyblock.value) return
        if (player !== client.player) return
        if (existing.isEmpty || existing === incoming || incoming.item !== existing.item) return

        val incomingLore = incoming.get(DataComponents.LORE)
        val missingLore = incomingLore == null || incomingLore.lines().isEmpty()
        val incomingId = incoming.get<GenericKontextItemDataResolver.ID, String>()
        val incomingUuid = incoming.get<GenericKontextItemDataResolver.UUID, String>()
        val incomingStars = incoming.get<GenericKontextItemDataResolver.STARS, Int>()
        if (!missingLore && incomingId != null && incomingUuid != null && incomingStars != null) return

        val existingId = existing.get<GenericKontextItemDataResolver.ID, String>() ?: return
        if (incomingId != null && incomingId != existingId) return

        val existingUuid = existing.get<GenericKontextItemDataResolver.UUID, String>()
        if (incomingUuid != null && existingUuid != null && incomingUuid != existingUuid) return

        val missingCustomData = incomingId == null ||
            missingLore ||
            (incomingUuid == null && existingUuid != null) ||
            (incomingStars == null && existing.get<GenericKontextItemDataResolver.STARS, Int>() != null)

        if (!missingCustomData) return

        existing.get(DataComponents.CUSTOM_DATA)?.let { incoming.set(DataComponents.CUSTOM_DATA, it) }
        if (missingLore) {
            existing.get(DataComponents.LORE)?.takeIf { it.lines().isNotEmpty() }?.let { incoming.set(DataComponents.LORE, it) }
        }
        if (!incoming.has(DataComponents.CUSTOM_NAME)) {
            existing.get(DataComponents.CUSTOM_NAME)?.let { incoming.set(DataComponents.CUSTOM_NAME, it) }
        }
    }
}
