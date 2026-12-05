"""
ASR700  |  Chapter 2: Perception & Sensor Simulation
File:    ch2_03_face_recognition_eigenfaces.py
Topic:   Section 2.5.2, Face recognition with the Eigenfaces method in OpenCV.

INSTALL FIRST:   pip install opencv-contrib-python numpy
(The face-recognition tools live in the "contrib" package, not in plain
opencv-python.)

FACE DETECTION vs FACE RECOGNITION
----------------------------------
 DETECTION    "Is there a face in this picture, and where?"  (a box around it)
 RECOGNITION  "WHOSE face is it?"  (compare to a database of known people)

THE BIG IDEA OF EIGENFACES (a real-world picture)
-------------------------------------------------
A face image of 100 x 100 pixels is 10,000 numbers: far too many to compare
directly. But most faces share a lot (two eyes, a nose, a mouth), so the
important differences can be described with only a handful of numbers.
Principal Component Analysis (PCA) finds those "main ways faces differ" and
calls each one an EIGENFACE. It is like a caricature artist who describes any
face with a few ingredients: "a bit more forehead, a bit narrower chin...".
Each person is then stored as a short recipe, and recognising someone means
finding the stored recipe closest to the new face's recipe.

THE OUTPUT OF predict()
-----------------------
 label       the ID of the person it thinks this is
 confidence  actually a DISTANCE: LOWER means a BETTER match
             (0 would be an identical match)

WHAT THE GUIDE LEFT OUT (added here so the code actually runs)
--------------------------------------------------------------
1. `faces` and `labels` (the training data) were only described in comments.
   We load them from a folder:  faces/<person_name>/*.jpg
2. `face_cascade` (the face DETECTOR) was used but never created. We load
   OpenCV's built-in Haar cascade file.
3. Eigenfaces needs EVERY image to be the same size, so every face is
   converted to grayscale and resized to FACE_SIZE before training/predicting.

Run it with:   python ch2_03_face_recognition_eigenfaces.py path_to_new_image.jpg
"""

import os
import sys
import numpy as np
import cv2
from cv2 import face      # the contrib module that holds the recognisers

FACE_SIZE = (100, 100)    # every face is resized to 100 x 100 pixels


def load_training_data(folder="faces"):
    """
    Read training faces from  faces/<person_name>/*.jpg  and return
        faces:  list of grayscale face images (all FACE_SIZE)
        labels: list of integers, one per image (one number per person)
        names:  dictionary label -> person name
    """
    faces, labels, names = [], [], {}

    if not os.path.isdir(folder):
        return faces, labels, names

    for label, person in enumerate(sorted(os.listdir(folder))):
        person_dir = os.path.join(folder, person)
        if not os.path.isdir(person_dir):
            continue
        names[label] = person
        for filename in os.listdir(person_dir):
            img = cv2.imread(os.path.join(person_dir, filename), cv2.IMREAD_GRAYSCALE)
            if img is None:
                continue
            faces.append(cv2.resize(img, FACE_SIZE))   # same size for every image
            labels.append(label)

    return faces, labels, names


def main():
    if len(sys.argv) < 2:
        print("Usage: python ch2_03_face_recognition_eigenfaces.py path_to_new_image.jpg")
        return

    # Create an EigenFaceRecognizer
    face_recognizer = face.EigenFaceRecognizer_create()

    # Faces and labels: load the prepared dataset and the matching labels.
    faces, labels, names = load_training_data("faces")
    if len(faces) < 2:
        print("Add training photos in faces/<person_name>/ (at least 2 people).")
        return

    # Train the recognizer on the faces and labels.
    # (Labels must be a NumPy array of integers.)
    face_recognizer.train(faces, np.array(labels))

    # The face DETECTOR: a pre-trained Haar cascade that finds faces in a picture.
    cascade_path = os.path.join(cv2.data.haarcascades, "haarcascade_frontalface_default.xml")
    face_cascade = cv2.CascadeClassifier(cascade_path)

    # Now let's use the trained recognizer to recognise a face from a new image.
    # Load a new image and detect the face first.
    new_image = cv2.imread(sys.argv[1])
    if new_image is None:
        print("Failed to load image.")
        return

    gray = cv2.cvtColor(new_image, cv2.COLOR_BGR2GRAY)   # detection works on grayscale

    # detectMultiScale(gray, scaleFactor=1.1, minNeighbors=4):
    #   scaleFactor 1.1  : shrink the image 10% at a time to find big and small faces
    #   minNeighbors 4   : a spot must be confirmed by 4 overlapping detections
    #                      (higher = fewer false alarms, but may miss real faces)
    detected = face_cascade.detectMultiScale(gray, 1.1, 4)

    if len(detected) == 0:
        print("No face detected in the new image.")
        return

    # Assume we have detected at least one face and take the first one.
    x, y, w, h = detected[0]
    roi_gray = gray[y:y + h, x:x + w]                    # crop to the face only
    roi_gray = cv2.resize(roi_gray, FACE_SIZE)           # must match the training size

    # Predict the label of the face.
    label, confidence = face_recognizer.predict(roi_gray)
    print(f"Label: {label} ({names.get(label, 'unknown')}) with Confidence: {confidence}")

    # Display the recognised face with the label drawn above it.
    cv2.putText(new_image, str(names.get(label, label)), (x, y - 4),
                cv2.FONT_HERSHEY_SIMPLEX, 0.8, (255, 255, 255), 2)
    cv2.rectangle(new_image, (x, y), (x + w, y + h), (0, 255, 0), 2)
    cv2.imshow('Face Recognition', new_image)
    cv2.waitKey(0)
    cv2.destroyAllWindows()


if __name__ == "__main__":
    main()
