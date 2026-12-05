import tkinter

class Mygui:
    def __init__(self):
        self.main_window = tkinter.Tk()
        self.label = tkinter.Label(self.main_window, text = "Hello Tk")
        self.label.pack()
        tkinter.mainloop()
        
# This line of code will never change
if __name__ == '__main__':
    mygui = Mygui()