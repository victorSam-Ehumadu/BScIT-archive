import tkinter as tk

root = tk.Tk()

root.title("Place Example")

root.configure(bg = "black")

root.geometry("200x200")

label = tk.Label(root, text = "Label", bg = "red")

label.place(x = 100, y = 100)

root.mainloop()