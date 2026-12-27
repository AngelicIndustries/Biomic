package industries.angelic.biomic.client.render;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.InputStream;
import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.Set;

import javax.imageio.ImageIO;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

import org.junit.Test;

import industries.angelic.biomic.content.ports.BlockWallLichen;
import industries.angelic.biomic.content.ports.PortBlocks;

public class CaveLichenRendererTest {

    @Test
    public void keepsSavedVineBitsAndInfersBothHorizontalFaces() {
        IBlockAccess world = (IBlockAccess) Proxy.newProxyInstance(
            getClass().getClassLoader(),
            new Class<?>[] { IBlockAccess.class },
            (proxy, method, args) -> switch (method.getName()) {
            case "getBlockMetadata" -> 5;
            case "isSideSolid" -> (int) args[1] == 61 && args[3] == ForgeDirection.UP
                || (int) args[1] == 63 && args[3] == ForgeDirection.DOWN;
            default -> throw new AssertionError(method);
            });
        int walls = BlockWallLichen.SOUTH | BlockWallLichen.NORTH;
        assertEquals(
            walls | BlockWallLichen.FLOOR | BlockWallLichen.CEILING,
            PortBlocks.COBBLESTONE_LICHEN.faces(world, 0, 62, 0));
        assertEquals(walls, PortBlocks.SUNBURST_LICHEN.faces(world, 0, 64, 0));
    }

    @Test
    public void eachLayerHasAPackagedCutoutSprite() throws Exception {
        Set<String> names = new HashSet<>();
        IIconRegister register = name -> {
            names.add(name);
            return null;
        };
        PortBlocks.COBBLESTONE_LICHEN.registerBlockIcons(register);
        PortBlocks.SUNBURST_LICHEN.registerBlockIcons(register);
        PortBlocks.REINDEER_LICHEN.registerBlockIcons(register);
        assertEquals(8, names.size());
        for (String name : names) {
            String path = "/assets/" + name.replace(":", "/textures/blocks/") + ".png";
            try (InputStream stream = getClass().getResourceAsStream(path)) {
                assertNotNull(path, stream);
                var sprite = ImageIO.read(stream);
                assertEquals(16, sprite.getWidth());
                assertEquals(16, sprite.getHeight());
                assertTrue(
                    sprite.getColorModel()
                        .hasAlpha());
            }
        }
    }
}
