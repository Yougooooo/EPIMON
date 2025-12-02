package com.epimon.game.map;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.List;

/**
 * Gère les zones de collision d'une map en chargeant les rectangles depuis la couche "collision" du fichier Tiled.
 */
public class CollisionLayer {
    private List<Rectangle> collisionRects;
    private float scaleX;
    private float scaleY;

    public CollisionLayer(TiledMap map, float scaleX, float scaleY) {
        this.scaleX = scaleX;
        this.scaleY = scaleY;
        collisionRects = new ArrayList<>();
        loadCollisions(map);
    }

    private void loadCollisions(TiledMap map) {
        MapLayer collisionLayer = map.getLayers().get("collision");

        if (collisionLayer == null) {
            System.out.println("ATTENTION : Aucune couche 'collision' trouvée dans la map !");
            return;
        }

        for (MapObject object : collisionLayer.getObjects()) {
            if (object instanceof RectangleMapObject) {
                Rectangle rect = ((RectangleMapObject) object).getRectangle();

                Rectangle scaledRect = new Rectangle(
                    rect.x * scaleX,
                    rect.y * scaleY,
                    rect.width * scaleX,
                    rect.height * scaleY
                );

                collisionRects.add(scaledRect);
                System.out.println("Zone de collision chargée (scaled) : x=" + scaledRect.x + ", y=" + scaledRect.y +
                                   ", width=" + scaledRect.width + ", height=" + scaledRect.height);
            }
        }

        System.out.println("Total zones de collision chargées : " + collisionRects.size());
        System.out.println("Scale appliqué : scaleX=" + scaleX + ", scaleY=" + scaleY);
    }

    public boolean isColliding(float x, float y, float width, float height) {
        Rectangle playerRect = new Rectangle(x, y, width, height);

        for (Rectangle collisionRect : collisionRects) {
            if (playerRect.overlaps(collisionRect)) {
                return true;
            }
        }

        return false;
    }

    public List<Rectangle> getCollisionRects() {
        return collisionRects;
    }
}
