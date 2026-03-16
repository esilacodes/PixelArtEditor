# Pixel Editor 🎨

A lightweight pixel art editor built with Java Swing. Perfect for creating game characters, sprites, and pixel artwork.

---

## Screenshot

![Pixel Editor](./screenshot.png)

## What is it?

Pixel Editor is a simple but powerful desktop application for creating pixel art. Ideal for game developers, pixel artists, and anyone interested in learning Java GUI programming.

---

## Features

### Basic Tools
- ✏️ **Pencil Tool** - Draw pixels one by one
- 🧹 **Eraser Tool** - Remove pixels
- 🪣 **Bucket Fill Tool** - Fill areas with color (Flood Fill algorithm)
- 🎨 **Color Picker** - Select and save colors

### Core Features
- ↩️ **Undo (Ctrl+Z)** - Revert your actions
- 🔍 **Mouse Wheel Zoom** - Zoom in and out
- ⊞ **Grid Display** - Toggle grid on/off
- 🎒 **Pixel Protection** - Prevent accidental pixel changes

### File & Canvas
- 📁 **Save as PNG** - Export your work
- 📂 **Load Images** - Open and edit existing images
- 📏 **Canvas Sizes** - 16×16, 32×32, 64×64, 128×128

### Color Management
- 🌈 **Recent Colors** - Access up to 20 previously used colors
- 🎯 **Active Color Display** - See your current color
- 👁️ **Preview Panel** - View your artwork at actual size

---

## Technologies Used

- Java
- Java Swing
- Graphics2D
- Stack (Undo system)
- Flood Fill Algorithm
- Event Handling

---

## Installation

### Requirements
- Java 8 or higher

### Steps

1. **Clone the repository**
```bash
git clone https://github.com/esilacodes/PixelArtEditor.git
cd pixel-editor
```

2. **Compile**
```bash
javac -d bin src/*.java
```

3. **Run**
```bash
java -cp bin PixelEditorApp
```

---

## Usage

### Getting Started

1. Open the application
2. Select canvas size from **CANVAS SIZE** (16, 32, 64, or 128)
3. Start creating!

### Tools

| Tool | How to Use |
|------|-----------|
| **Pencil** | Click and drag to draw pixels |
| **Eraser** | Click and drag to erase pixels |
| **Bucket** | Click an area to fill it with color |
| **Color Picker** | Select a color from the palette |

### Operations

**Select Color** → Choose from palette → Color shows in active color area

**Draw** → Select pencil → Draw on canvas

**Erase** → Select eraser → Erase on canvas

**Fill Area** → Select bucket → Click area to fill

**Undo** → Press Ctrl+Z or click Undo button

---

## Keyboard Shortcuts

| Shortcut | Action |
|----------|--------|
| **Ctrl+Z** | Undo |
| **Ctrl+S** | Save |
| **Ctrl+O** | Open |
| **Mouse Scroll Up** | Zoom In |
| **Mouse Scroll Down** | Zoom Out |

---

## File Operations

### Save
- Go to **FILE** → **SAVE**
- Saves in PNG format
- Choose your location

### Open
- Go to **FILE** → **OPEN**
- Load PNG, JPG, or BMP images
- Edit loaded images

---

## Protect Painted Areas

1. Check the box in **SECURITY** section
2. Selected pixels are protected
3. Prevent accidental changes
4. Uncheck to remove protection

---

## Color Management

- Select colors from the **PALETTE**
- Selected color appears in **ACTIVE COLOR** area
- Last 20 colors are saved for quick access
- Create new colors with color picker

---

## Preview Panel

- Left panel shows **PREVIEW** area
- See your work at actual size while zoomed in on canvas
- Helps maintain perspective while working

---

## Classes

**Pixel** - Represents a single pixel (position, color, state)

**PixelCanvas** - Canvas data model, manages pixel operations

**DrawController** - Controls drawing tools and operations

**ToolBarPanel** - Creates UI and arranges buttons

---


## Use Cases

✅ **Game Development** - Design characters and sprites  
✅ **Pixel Art** - Practice and create artwork  
✅ **Learning** - Study Java GUI and data structures  
✅ **Quick Prototypes** - Create concept art  
