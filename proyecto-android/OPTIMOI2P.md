# OptimoI2P 0.1.0

I2P para el navegador Optimo, como app aparte. Es i2pd para Android (PurpleI2P, licencia BSD-3, ver `LICENSE`) tal cual, con tres cambios:

- Nombre y paquete propios: `com.optimo.i2p`, «OptimoI2P».
- Solo arm64 y arm de 32 bits (sin x86): menos peso y menos tiempo de compilación.
- Una tarjeta de estado arriba de la pantalla principal: dice si I2P está arrancando, conectando (túneles y routers) o **listo para navegar**, y los proxies locales (HTTP `127.0.0.1:4444`, SOCKS `127.0.0.1:4447`).

El código de i2pd está en `binary/jni/i2pd`, en el commit fijado por el proyecto original (`56958857c9f00b1de2cbbe55dd3a853310e608be`, ver `binary/jni/i2pd/.commit-fijado`). No hay submódulos.

## Compilar
Sube el proyecto a un repositorio de GitHub: Actions (`.github/workflows/build.yml`) compila y deja el APK como artefacto. Para firmar con la clave de Optimo (necesario cuando se conecte con Optimo), copia `apk-build/debug.keystore` a la raíz; sin él usa la clave de depuración por defecto.

Estado: **sin compilar ni probar**.

## Probar
- [ ] Compila y el APK instala.
- [ ] Iniciar: pasa por «Arrancando» y «Conectando con la red I2P» (túneles y routers suben); a los minutos dice «Conectado a I2P · listo para navegar».
- [ ] Con otro navegador (o Optimo con proxy «Otro proxy…» = `http://127.0.0.1:4444`) abre una dirección `.i2p`.
- [ ] Detener y volver a iniciar funciona.
- [ ] La notificación aparece mientras el router corre.
