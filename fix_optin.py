import pathlib
p = pathlib.Path("app/src/main/java/com/example/ui/screens/ChannelsScreen.kt")
s = p.read_text()

old = ".focusProperties { enter = FocusRequester.Cancel }"
new = ".focusProperties { enter = { FocusRequester.Cancel } }"
assert s.count(old) == 1, "enter block not found"
s = s.replace(old, new)

imp = "import androidx.compose.ui.ExperimentalComposeUiApi\n"
assert s.count(imp) == 0, "import already present"
anchor = "import androidx.compose.ui.Alignment\n"
assert s.count(anchor) == 1, "import anchor not found"
s = s.replace(anchor, anchor + imp)

old_sig = "@Composable\nprivate fun TvChannelsContent("
new_sig = "@Composable\n@OptIn(ExperimentalComposeUiApi::class)\nprivate fun TvChannelsContent("
assert s.count(old_sig) == 1, "TvChannelsContent signature not found"
s = s.replace(old_sig, new_sig)

p.write_text(s)
print("OK: enter lambda + OptIn applied")
