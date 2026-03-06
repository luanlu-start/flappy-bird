/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package pkg2dgamesframework;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;

/**
 * Represents a single frame of an animation, defined as a rectangular region
 * on a larger sprite sheet image. This class handles extracting, rotating,
 * and drawing this specific frame.
 *
 * @author Istiak (Original author), Group 6 - SE1907 (Modifications)
 */
public class AFrameOnImage {

    /** Flag to enable or disable drawing of the frame's bounding box for debugging. */
    private boolean debugRectEnabled = false;

    /** An array holding the dimensions and position of the frame on the sprite sheet: {x, y, width, height}. */
    private int[] frameBounds = new int[4];

    /**
     * Constructs a new animation frame.
     *
     * @param xOnImage The x-coordinate of the top-left corner of the frame on the sprite sheet.
     * @param yOnImage The y-coordinate of the top-left corner of the frame on the sprite sheet.
     * @param width    The width of the frame.
     * @param height   The height of the frame.
     */
    public AFrameOnImage(int xOnImage, int yOnImage, int width, int height) {
        frameBounds[0] = xOnImage;
        frameBounds[1] = yOnImage;
        frameBounds[2] = width;
        frameBounds[3] = height;
    }

    /**
     * Enables or disables the drawing of a debug rectangle around the frame.
     *
     * @param enable Set to true to show the debug rectangle, false to hide it.
     */
    public void setDebugRectVisible(boolean enable) {
        this.debugRectEnabled = enable;
    }

    /**
     * Returns the bounding dimensions of the frame on the sprite sheet.
     *
     * @return An integer array containing [x, y, width, height].
     */
    public int[] getBounds() {
        return frameBounds;
    }

    /**
     * Draws the animation frame onto the specified graphics context.
     * The frame is extracted from the sprite sheet, rotated, and then drawn.
     *
     * @param x         The x-coordinate on the screen where the frame should be drawn.
     * @param y         The y-coordinate on the screen where the frame should be drawn.
     * @param image     The source sprite sheet (BufferedImage) containing the frame.
     * @param g2        The Graphics2D context to draw on.
     * @param anchor    (Currently unused) An anchor point for drawing.
     * @param rotation  The rotation angle in radians. The rotation is performed around the center of the frame.
     */
    public void paint(int x, int y, BufferedImage image, Graphics2D g2, int anchor, float rotation) {
        // Extract the sub-image corresponding to this frame from the sprite sheet.
        BufferedImage frameImage = image.getSubimage(frameBounds[0], frameBounds[1], frameBounds[2], frameBounds[3]);

        // Create a transformation to rotate the image around its center.
        AffineTransform tx = new AffineTransform();
        tx.rotate(rotation, frameImage.getWidth() / 2.0, frameImage.getHeight() / 2.0);

        // Create an operation that will apply the transformation.
        AffineTransformOp op = new AffineTransformOp(tx, AffineTransformOp.TYPE_BILINEAR);
        
        // Apply the rotation filter to the frame image.
        frameImage = op.filter(frameImage, null);

        // Draw the rotated image at the specified screen coordinates.
        g2.drawImage(frameImage, x, y, null);

        // If debug mode is enabled, draw the bounding box.
        if (debugRectEnabled) {
            paintBounds(g2, x, y);
        }
    }

    /**
     * Draws a red rectangle around the frame's position on the screen for debugging.
     *
     * @param g The Graphics2D context to draw on.
     * @param x The x-coordinate where the frame is drawn.
     * @param y The y-coordinate where the frame is drawn.
     */
    private void paintBounds(Graphics2D g, int x, int y) {
        g.setColor(Color.RED);
        g.drawRect(x, y, frameBounds[2], frameBounds[3]);
    }
}
