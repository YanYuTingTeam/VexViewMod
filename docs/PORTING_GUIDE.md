# VexView 2.7.3 · 1.12.2 → 1.8.9 API 对照

本文保留移植时核对的 Minecraft 和 Forge 接口差异. 构建与测试请看 [README](../README.md#构建), 实际移植结果见 [1.8.9 验证报告](VERIFICATION-1.8.9.md).

## Types and packages

| 1.12.2 | 1.8.9 |
| --- | --- |
| `net.minecraft.util.text.ITextComponent` | `net.minecraft.util.IChatComponent` |
| `TextComponentString` | `ChatComponentText` |
| `TextComponentTranslation` | `ChatComponentTranslation` |
| `TextFormatting` | `EnumChatFormatting` |
| `net.minecraft.util.math.BlockPos` | `net.minecraft.util.BlockPos` |
| `net.minecraft.util.math.MathHelper` | `net.minecraft.util.MathHelper` |
| `net.minecraft.client.renderer.BufferBuilder` | `net.minecraft.client.renderer.WorldRenderer` |
| `net.minecraft.client.renderer.entity.RenderLivingBase` | `...entity.RendererLivingEntity` |
| `net.minecraft.client.renderer.RenderItem` | `net.minecraft.client.renderer.entity.RenderItem` |
| `net.minecraft.client.renderer.entity.RenderManager#renderEntity` | `#doRenderEntity` |
| `net.minecraft.init.SoundEvents` / `net.minecraft.util.SoundEvent` | **absent** — use `PositionedSoundRecord` (below) |
| `CPacketPing` / `CPacketServerQuery` / `SPacketPong` / `SPacketServerInfo` | `C01PacketPing` / `C00PacketServerQuery` / `S01PacketPong` / `S00PacketServerInfo` |
| `net.minecraft.entity.item.EntityMinecartCommandBlock` | `net.minecraft.entity.EntityMinecartCommandBlock` |
| `net.minecraft.entity.item.EntityMinecartMobSpawner` | `net.minecraft.entity.ai.EntityMinecartMobSpawner` |
| `net.minecraft.entity.item.EntityMinecart` (abstract) | `EntityMinecartEmpty` / subclasses |

## Members

| 1.12.2 | 1.8.9 |
| --- | --- |
| `Minecraft#player` / `#world` / `#fontRenderer` | `#thePlayer` / `#theWorld` / `#fontRendererObj` |
| `Minecraft#getRenderPartialTicks()` | `Minecraft#timer` is private → `lk.vexview.compat.VexReflect.partialTicks()` |
| `GuiButton#x` `#y` / `GuiTextField#x` `#y` | `#xPosition` / `#yPosition` (still `width`, `height`) |
| `GuiButton#drawButton(Minecraft,int,int,float)` | `#drawButton(Minecraft,int,int)` (the 4-arg form is a different method on 1.8.9 — overriding it means the button is never drawn) |
| `GuiScreen#drawHoveringText` (public) | `protected` — call it from a `GuiScreen` subclass only |
| `GuiScreen#selectedButton` (public) | private → `VexReflect.setSelectedButton(screen, button)` |
| `ItemStack#getCount()` / `#setCount(n)` | `stackSize` field |
| `ItemStack.EMPTY` | `null` |
| `Item#getTranslationKey()` | `#getUnlocalizedName()` |
| `Item#getTooltip(EntityPlayer, ITooltipFlag)` | `#getTooltip(EntityPlayer, boolean advanced)` |
| `Slot#xPos` / `#yPos` | `#xDisplayPosition` / `#yDisplayPosition` |
| `PacketBuffer#readItemStack()` / `#writeItemStack(s)` | `#readItemStackFromBuffer()` / `#writeItemStackToBuffer(s)` |
| `Tessellator#getBuffer()` | `#getWorldRenderer()` |
| `RenderGameOverlayEvent.Pre#getType()`/`#getResolution()`/`#getPartialTicks()` | public fields `type` / `resolution` / `partialTicks` |
| `GuiScreenEvent.DrawScreenEvent#getMouseX/getMouseY/getRenderPartialTicks/getGui` | public fields `mouseX` / `mouseY` / `renderPartialTicks` / `gui` |
| `GuiOpenEvent#getGui()` / `#setGui(g)` | public field `gui` |
| `FMLNetworkEvent.ClientCustomPacketEvent#getPacket()` | `#packet()` |
| `ServerStatusResponse#getPlayers()` / `#getVersion()` | `#getPlayerCountData()` / `#getServerVersion()` |
| `GlStateManager.SourceFactor/DestFactor` enums | absent → `GL11.GL_SRC_ALPHA` etc. with `GlStateManager.tryBlendFuncSeparate(int,int,int,int)` |
| `PotionEffect#getPotion()` | `#getPotionID()` (int) → `Potion.potionTypes[id]` |
| `Potion(boolean,int)` | `Potion(int, ResourceLocation, int)` |
| `EntityMinecart#getType()` | `#getMinecartType()` returning `EntityMinecart.EnumMinecartType` |
| `KeyBinding#isActiveAndMatches(int)` | compare `#getKeyCode()` |

## 1.8.9 API notes that bite

* Sounds: `Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F))`
  (`net.minecraft.client.audio.PositionedSoundRecord`).
* Rendering with a `Tessellator`:
  `WorldRenderer r = Tessellator.getInstance().getWorldRenderer(); r.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX); r.pos(x,y,z).tex(u,v).endVertex(); Tessellator.getInstance().draw();`
  (`WorldRenderer#pos` also exists in the 1.8.9 `WorldRenderer`; `color`, `norm`, `endVertex` are there too.)
* Chat components: `IChatComponent#getFormattedText()`, `#getUnformattedText()`, `#appendSibling(IChatComponent)`,
  `#appendText(String)`, `#setChatStyle(ChatStyle)`.
* `GuiScreen#drawScreen(int,int,float)` throws nothing; `mouseClicked`/`keyTyped` throw `IOException`.
* `GuiScreen#drawHoveringText(List<String>, int, int)` or `(List, int, int, FontRenderer)`.
* `Gui#drawTexturedModalRect(int,int,int,int,int,int)` and `drawModalRectWithCustomSizedTexture(int,int,float,float,int,int,int,int)`
  both exist.
* HUD element types are `RenderGameOverlayEvent.ElementType.{ALL,HELMET,PORTAL,CROSSHAIRS,BOSSHEALTH,ARMOR,HEALTH,FOOD,AIR,HOTBAR,EXPERIENCE,TEXT,HEALTHMOUNT}` —
  there is no `BOSSINFO` on 1.8.9.
* `ForgeHooks` exists (`net.minecraftforge.common.ForgeHooks`), `FMLClientHandler.instance().getClient()` exists.
