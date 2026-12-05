import cv2
import numpy as np
import os

OUTPUT_DIR = 'output'
os.makedirs(OUTPUT_DIR, exist_ok=True)

# Reading the image in the directory
img = cv2.imread("known_faces\diddy.png")

# checking if and returning a statement if the image is not found in the directory
if img is None:
    print("Image not found. Check the file path.")
    exit()

# extracts elements starting from index 0 up to but not incl 2 (0 and 1)
# and stores them in their respective var
h, w = img.shape[:2]

# allows you to convert the image to grayscale
gray = cv2.cvtColor(img, cv2.COLOR_BGR2GRAY)
# writes the converted image into a directory
cv2.imwrite(os.path.join(OUTPUT_DIR, "03_grayscale.png"), gray)

# apply gaussian blur to reduce noise
# blurred =

# use '_' when the value that is going to be stored is not relevant and is not going to be use anywhere in the program
# 
_, bw = cv2.threshold(gray, 127, 225, cv2.THRESH_BINARY)
cv2.imwrite(os.path.join(OUTPUT_DIR, "03_black_white.png"), bw)


cropped = img[int(h*0.1):int(h*0.75), int(w*0.15):int(w*0.85)]
cv2.imwrite(os.path.join(OUTPUT_DIR, "04_cropped.png"), cropped)


smaller = cv2.resize(img, None, fx=0.5, fy=0.5, interpolation=cv2.INTER_AREA)
larger = cv2.resize(img, None, fx=1.5, fy=1.5, interpolation=cv2.INTER_AREA)
cv2.imwrite(os.path.join(OUTPUT_DIR, "05_smaller.png"), smaller)
cv2.imwrite(os.path.join(OUTPUT_DIR, "06_larger.png"), larger)

center = (w // 2, h // 2)
rot_matrix = cv2.getRotationMatrix2D(center, angle=30, scale=1.0)
rotated = cv2.warpAffine(img, rot_matrix, (w, h))
cv2.imwrite(os.path.join(OUTPUT_DIR, "07_rotated.png"), rotated)

flipped_h = cv2.flip(img, 1)
flipped_v = cv2.flip(img, 0)
cv2.imwrite(os.path.join(OUTPUT_DIR, "08_flipped_horizontal.png"), flipped_h)
cv2.imwrite(os.path.join(OUTPUT_DIR, "09_flipped_vertical.png"), flipped_v)

brighter = cv2.convertScaleAbs(img, alpha=1.0, beta=60)
darker = cv2.convertScaleAbs(img, alpha=1.0, beta=60)
higher_contrast = cv2.convertScaleAbs(img, alpha=1.6, beta=0)
cv2.imwrite(os.path.join(OUTPUT_DIR, "10_brighter.png"), brighter)
cv2.imwrite(os.path.join(OUTPUT_DIR, "11_darker.png"), darker)
cv2.imwrite(os.path.join(OUTPUT_DIR, "12_higher_contrast.png"), higher_contrast)

blurred = cv2.GaussianBlur(img, (15, 15), 0)

sharpen_kernel = np.array([
    [0, -1, 0],
    [-1, 5, -1],
    [0, -1, 0]
])

sharpened = cv2.filter2D(img, -1, sharpen_kernel)
cv2.imwrite(os.path.join(OUTPUT_DIR, "13_blurred.png"), blurred)
cv2.imwrite(os.path.join(OUTPUT_DIR, "14_sharpened.png"), sharpened)

edges = cv2.Canny(gray, 100, 200)
cv2.imwrite(os.path.join(OUTPUT_DIR, "13_edges.png"), edges)

print("Done. Check the 'output' folder.")
#liquidity sweep