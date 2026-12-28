# API que morreu no 1.21.4

Nada apagado: tudo aqui volta com um `git mv` ao contrario.

## ShaderInstanceNamespaceMixin.java
Deixava mods usarem shaders fora do namespace `minecraft` (ex.:
`codechickenlib:shaders/core/foo.json`). Assentava em duas classes que ja nao
existem: `net.minecraft.client.renderer.ShaderInstance` (o sistema de shaders foi
reescrito no 1.21.x; agora e `CompiledShaderProgram`, com construtor privado) e
`net.fabricmc.fabric.impl.client.rendering.FabricShaderProgram`.

**Perda:** shaders de mods em namespaces proprios podem nao carregar. Por
verificar se o sistema novo ja resolve isto sozinho.

## modelos/ — o sistema de geometria de modelos (1.21.4)

O NeoForge **apagou** estas cinco classes no 1.21.4; nao mudaram de pacote
(procuradas por nome em toda a arvore deles):

    BakedModelWrapper  CompositeModel  ElementsModel  IUnbakedGeometry  SeparateTransformsModel

No lugar delas puseram `AbstractUnbakedModel`, `ExtendedUnbakedModel`,
`DelegateUnbakedModel`, `IDynamicBakedModel`, `IModelBuilder` e
`NeoForgeModelProperties` — **essas estao todas no projeto**, por isso a
superficie de API que um mod de 1.21.4 usa esta la.

Com elas vao os tres ficheiros do NeoBridge que faziam a ponte para o sistema
velho, e que assentavam no `ItemOverrides` (que tambem desapareceu do vanilla)
e na assinatura antiga de baking:

    GeometryLoaders  CompositeGeometry  BlockModelGeometryMixin

**LACUNA, nao perda temporaria:** um mod de 1.21.4 com geometria propria (modelos
OBJ, compostos) usa as interfaces NOVAS, e a ponte para essas ainda nao existe.
Isto nao e um porte do que esta aqui — e uma ponte nova, contra outra API. Fica
anotado como trabalho por fazer, nao como arranjo adiado.

## ponte/ — ficheiros do NeoBridge reescritos para o 1.21.4

Os `.antes-1.21.4` sao os originais, tal como estavam no commit `fe12a97`; a versao nova esta em `src/`. O
`ModelEvent.java.forma-1.21.1` e o evento com a forma antiga: no `src/` esta agora a do NeoForge 1.21.4.

O `SwordItemMixin` saiu mesmo: servia o construtor `SwordItem(Tier, Properties, Tool)`, que o NeoForge do 1.21.4
trocou por `SwordItem(Item.Properties)`.
