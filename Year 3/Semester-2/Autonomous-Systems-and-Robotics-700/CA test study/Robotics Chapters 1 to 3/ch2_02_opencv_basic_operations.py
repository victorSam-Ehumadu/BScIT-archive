"""
ASR700  |  Chapter 2: Perception & Sensor Simulation
File:    ch2_02_opencv_basic_operations.py
Topic:   Section 2.5, Introduction to OpenCV: read, display, save, resize,
         rotate and crop an image.

SET-UP (from the study guide, section 2.5)
------------------------------------------
A "virtual environment" is a private folder of Python packages for ONE
project, so different projects never clash (like giving each project its own
toolbox). Run these in a terminal:

    # Install virtualenv if it's not installed
    pip install virtualenv

    # Create a virtual environment
    virtualenv opencv-env

    # Activate the virtual environment
    # On Windows
    opencv-env\\Scripts\\activate
    # On MacOS/Linux
    source opencv-env/bin/activate

    # Then install the libraries used here
    pip install opencv-python numpy

WHAT IS AN IMAGE TO A COMPUTER?
-------------------------------
A picture is just a grid of numbers. Each little square (pixel) holds a number
from 0 (black) to 255 (white) for a grayscale image, or THREE numbers for a
colour image (how much Blue, Green and Red). Written as a function:
        I(x, y)       = brightness of the pixel at column x, row y
        I(x, y) = (B, G, R) for a colour pixel
Because an image is a NumPy array, we can use ordinary array tricks on it.
This is why "image.shape" gives (height, width, channels).

IMPORTANT QUIRK: OpenCV stores colour as BGR (Blue, Green, Red), NOT the usual
RGB. (255, 0, 0) is therefore pure BLUE in OpenCV.

Run it with:   python ch2_02_opencv_basic_operations.py [optional_image.jpg]
(If you do not pass an image, the script draws a small test picture so that
every step still runs.)
"""

import sys
import numpy as np
import cv2


# def make_test_image(path="path_to_image.jpg"):
#     """
#     Create a simple 600x800 colour picture (a blue/green/red patch and a white
#     circle) so the demo works even with no photo on your computer.
#     """
#     img = np.zeros((600, 800, 3), dtype=np.uint8)       # black canvas (height 600, width 800)
#     img[:, :, 0] = np.linspace(0, 255, 800, dtype=np.uint8)   # Blue channel: left-to-right fade
#     img[:, :, 1] = np.linspace(255, 0, 600, dtype=np.uint8).reshape(-1, 1)  # Green: top-to-bottom fade
#     cv2.circle(img, (400, 300), 120, (255, 255, 255), -1)     # filled white circle
#     cv2.imwrite(path, img)


def main():
    # # Use a path given on the command line, otherwise our generated test image.
    # image_path = sys.argv[1] if len(sys.argv) > 1 else "path_to_image.jpg"
    # if len(sys.argv) <= 1:
    #     make_test_image(image_path)

    # ------------------------------------------------------------------
    # 2.5.1 Reading an image
    # ------------------------------------------------------------------
    # cv2.imread loads the file into a NumPy array in BGR order.
    image = cv2.imread("images\image.jpg")

    # It's good practice to check if the image has been loaded properly.
    # imread does NOT crash on a wrong path; it quietly returns None.
    if image is not None:
        print("Image loaded successfully!")
    else:
        print("Failed to load image.")
        return

    print("Image shape (height, width, channels):", image.shape)

    # ------------------------------------------------------------------
    # 2.5.2 Displaying an image
    # ------------------------------------------------------------------
    # Un-comment these lines on a computer with a screen. (They are commented
    # out so the script also runs on servers without a display.)
    # cv2.imshow('Displayed Image', image)
    # cv2.waitKey(0)            # Wait indefinitely for a key press
    # cv2.destroyAllWindows()   # Destroy all windows once a key is pressed

    # ------------------------------------------------------------------
    # 2.5.3 Saving an image
    # ------------------------------------------------------------------
    # imwrite chooses the format from the file extension (.jpg, .png ...).
    cv2.imwrite('path_to_save_new_image.jpg', image)

    # ------------------------------------------------------------------
    # 2.5.4 Scaling (resizing) an image
    # ------------------------------------------------------------------
    # Why resize? Smaller images need less computer power, which matters when
    # a robot has to process many camera frames every second.

    # Option A: resize by specifying exact dimensions.
    # NOTE the order is (width, height), which is the opposite of image.shape!
    new_width, new_height = 800, 600
    resized_image = cv2.resize(image, (new_width, new_height))

    # Option B: resize by specifying a scaling factor.
    scale_percent = 50     # reduces the size to 50% of its original
    # image.shape[1] is the width and image.shape[0] is the height.
    width = int(image.shape[1] * scale_percent / 100)
    height = int(image.shape[0] * scale_percent / 100)
    resized_image = cv2.resize(image, (width, height))
    print("Resized to 50%:", resized_image.shape)

    # ------------------------------------------------------------------
    # 2.5.5 Rotating an image
    # ------------------------------------------------------------------
    # Rotation uses a small 2x3 "transformation matrix". It tells OpenCV how
    # to move every pixel. The matrix is built from three ingredients:
    center = (image.shape[1] // 2, image.shape[0] // 2)   # rotate about the middle
    angle = 90                                            # angle in degrees
    scale = 1.0                                           # 1.0 = keep the same size

    # NOTE: the guide's comment says "clockwise", but in OpenCV a POSITIVE
    # angle turns the picture COUNTER-clockwise. Use angle = -90 for clockwise.
    rotation_matrix = cv2.getRotationMatrix2D(center, angle, scale)

    # warpAffine applies the matrix to every pixel. The last argument is the
    # output size (width, height). Keeping the original size means the corners
    # of a non-square image can be cut off after a 90 degree turn.
    rotated_image = cv2.warpAffine(image, rotation_matrix,
                                   (image.shape[1], image.shape[0]))

    # ------------------------------------------------------------------
    # 2.5.6 Cropping an image
    # ------------------------------------------------------------------
    # Define the region of interest (ROI) coordinates.
    start_row, start_col = 100, 100    # starting coordinates of the ROI (top-left)
    end_row, end_col = 400, 400        # ending coordinates of the ROI (bottom-right)

    # Because an image is a NumPy array, cropping is just "array slicing":
    # take rows start_row..end_row and columns start_col..end_col.
    # Real-world use: a robot crops to just the traffic light and ignores the rest.
    cropped_image = image[start_row:end_row, start_col:end_col]
    print("Cropped shape:", cropped_image.shape)

    # Save the results so you can open and inspect them.
    cv2.imwrite('resized.jpg', resized_image)
    cv2.imwrite('rotated.jpg', rotated_image)
    cv2.imwrite('cropped.jpg', cropped_image)
    print("Saved resized.jpg, rotated.jpg and cropped.jpg")


if __name__ == "__main__":
    main()
