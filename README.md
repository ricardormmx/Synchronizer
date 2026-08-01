# Synchronizer
Plugin para servidores de Minecraft que permite sincronizar datos de los jugadores a través de múltiples servidores.

## Características
- Sincronización de inventario, efectos de poción, estadísticas y otros datos del jugador.
- Sincronización periódica con un intervalo configurable.
- Guardado persistente en MongoDB.
- Compatible con Minecraft 1.21.1+

## Comandos y permisos
| Característica         | Descripción                         | Permiso               |
|------------------------|-------------------------------------|-----------------------|
| `/synchronizer`        | Comando base                        | `sync.command`        |
| `/synchronizer reload` | Recarga la configuración del plugin | `sync.command.reload` |
 
Con el permiso `sync.*` tienes acceso a todas las características que requieren permisos.

# Instalación
1. Coloca el archivo JAR del plugin en la carpeta `plugins` de tu servidor de Minecraft.
2. Inicia el servidor para generar los archivos de configuración.
3. Apaga el servidor.
4. Edita el archivo `config.yml` para configurar la conexión a MongoDB y otros ajustes según tus necesidades.
5. Inicia el servidor nuevamente para aplicar la configuración.

Nota: La conexión a MongoDB solo se realiza una vez al iniciar el servidor, por lo que si cambias la configuración de MongoDB, necesitarás reiniciar el servidor para que los cambios surtan efecto. Cualquier otra configuración se aplica al recargar la configuración con el comando `/synchronizer reload`.
