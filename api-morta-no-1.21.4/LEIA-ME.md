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
