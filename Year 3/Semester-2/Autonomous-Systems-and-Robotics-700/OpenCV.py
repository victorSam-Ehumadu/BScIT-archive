from deepface import DeepFace
import cv2
import os

known_faces_dir = "../known_faces"
known_face_names = []
known_face_paths = []

for filename in os.listdir(known_faces_dir):
    if filename.endswith(".png"):
        filepath = os.path.join(known_faces_dir, filename)
        known_face_paths.append(filepath)
        known_face_names.append(os.path.splitext(filename)[0])

image_path = "group_photo.png"
image_bgr = cv2.imread(image_path)

detections = DeepFace.extract_faces(img_path=image_path, detector_backend="opencv")

for det in detections:
    fa = det["facial_area"]
    x, y, w, h = fa["x"], fa["y"], fa["w"], fa["h"]

    # Crop detected face
    face_crop = image_bgr[y:y+h, x:x+w]

    # Save temporarily to compare
    temp_face_path = "temp_face.jpg"
    cv2.imwrite(temp_face_path, face_crop)

    name = "Unknown"
    best_score = float("inf")

    # Compare with known faces
    for ref_path, ref_name in zip(known_face_paths, known_face_names):
        try:
            result = DeepFace.verify(
                img1_path=temp_face_path,
                img2_path=ref_path,
                model_name="Facenet",
                detector_backend="opencv",
                enforce_detection=False
            )
            if result["verified"] and result["distance"] < best_score:
                best_score = result["distance"]
                name = ref_name
        except Exception as e:
            continue

    # Draw bounding box and label
    cv2.rectangle(image_bgr, (x, y), (x + w, y + h), (0, 0, 255), 2)
    cv2.putText(image_bgr, name, (x, y - 10),
                cv2.FONT_HERSHEY_SIMPLEX, 0.6, (0, 0, 255), 2)

cv2.imshow("Recognised Faces", image_bgr)
cv2.waitKey(0)
cv2.destroyAllWindows()