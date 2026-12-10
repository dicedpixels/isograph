# Isograph

Grid overlay for building, showing rectangles, lines and circles.

## ✨ Features

Overlay controls are available through the `/isograph` command. Options are also configurable through Mod Menu or
`config/isograph.json`. Keybindings can be configured under Controls.

<table>
    <tr>
        <td><b>Show and hide</b> <code>/isograph show</code> <code>/isograph hide</code><br>
            <small>Toggles the overlay.</small></td>
    </tr>
    <tr>
        <td><b>Display modes</b> <code>/isograph display lines|blocks|circles</code><br>
            <small>Switches between line, rectangle and circle overlays.</small></td>
    </tr>
    <tr>
        <td><b>Chunk borders</b> <code>/isograph preset chunks</code><br>
            <small>Shows a 16x16 grid aligned to chunk borders.</small></td>
    </tr>
    <tr>
        <td><b>Align to player</b> <code>/isograph here</code><br>
            <small>Centers the grid around the player.</small></td>
    </tr>
    <tr>
        <td><b>Fix height</b> <code>/isograph fixy [y]</code><br>
            <small>Fixes the grid to a height, or lets it follow the player.</small></td>
    </tr>
    <tr>
        <td><b>Distance</b> <code>/isograph distance &lt;d&gt;</code><br>
            <small>Sets how far the overlay is shown.</small></td>
    </tr>
    <tr>
        <td><b>Spacing</b> <code>/isograph &lt;x&gt; [z]</code><br>
            <small>Sets the grid spacing in blocks. Omit <code>z</code> to use the same spacing on both
                axes.</small></td>
    </tr>
</table>

## 🛠️ Development

Requires [Tessel](https://github.com/dicedpixels/tessel) and
[Mod Menu](https://github.com/TerraformersMC/ModMenu).
