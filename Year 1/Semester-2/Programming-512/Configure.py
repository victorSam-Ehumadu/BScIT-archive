import tkinter as tk

root = tk.Tk()

# The title, aspect ratio and background color
root.title("My Tkinter Window")
root.geometry("400x300")
root.configure(bg="black")

def change_textncolor():
    label.configure(text = "Button clicked!")
    root.configure(bg="red")
    label2 = tk.Label(root, text = "Bob the bird!")
    label2.pack()
label = tk.Label(root, text = "Hello, Tkinter!")
label.pack()

button = tk.Button(root, text = "Click me!", command = change_textncolor)
button.pack()

root.mainloop()