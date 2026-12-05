import tkinter as tk

# Customise the window
root = tk.Tk()

# The title, aspect ratio and background color
root.title("My Tkinter Window")
root.geometry("400x300")
root.configure(bg="black")

label = tk.Label(root, text = "Hello, Tkinter!")
entry = tk.Entry(root, width = 20)
label.pack()
entry.pack()

# Starting the main event loop
root.mainloop()