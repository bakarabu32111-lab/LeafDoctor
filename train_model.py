# Run this in Google Colab (Runtime > Change runtime type > GPU).
# It trains a plant-disease model on the PlantVillage dataset and exports:
#   plant_model.tflite  and  labels.txt
# Copy both files into: app/src/main/assets/
!pip -q install tensorflow-datasets

import tensorflow as tf
import tensorflow_datasets as tfds

IMG = 224
BATCH = 32

(train_ds, val_ds), info = tfds.load(
    "plant_village",
    split=["train[:80%]", "train[80%:]"],
    as_supervised=True,
    with_info=True,
)
class_names = info.features["label"].names
print(len(class_names), "classes")

def prep(img, label):
    img = tf.image.resize(img, (IMG, IMG))
    return tf.cast(img, tf.float32), label   # keep 0..255, scaling happens inside the model

train_ds = (train_ds.map(prep, num_parallel_calls=tf.data.AUTOTUNE)
            .shuffle(2000).batch(BATCH).prefetch(tf.data.AUTOTUNE))
val_ds = val_ds.map(prep, num_parallel_calls=tf.data.AUTOTUNE).batch(BATCH).prefetch(tf.data.AUTOTUNE)

base = tf.keras.applications.MobileNetV2(input_shape=(IMG, IMG, 3), include_top=False, weights="imagenet")
base.trainable = False

inputs = tf.keras.Input(shape=(IMG, IMG, 3))
x = tf.keras.applications.mobilenet_v2.preprocess_input(inputs)   # (x/127.5)-1 inside the model
x = base(x, training=False)
x = tf.keras.layers.GlobalAveragePooling2D()(x)
x = tf.keras.layers.Dropout(0.2)(x)
outputs = tf.keras.layers.Dense(len(class_names), activation="softmax")(x)
model = tf.keras.Model(inputs, outputs)

model.compile(optimizer="adam", loss="sparse_categorical_crossentropy", metrics=["accuracy"])
model.fit(train_ds, validation_data=val_ds, epochs=4)

converter = tf.lite.TFLiteConverter.from_keras_model(model)
converter.optimizations = [tf.lite.Optimize.DEFAULT]
open("plant_model.tflite", "wb").write(converter.convert())
open("labels.txt", "w").write("\n".join(class_names))

from google.colab import files
files.download("plant_model.tflite")
files.download("labels.txt")
