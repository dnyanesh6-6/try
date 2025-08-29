//// Initialize CodeMirror
//const editor = CodeMirror(document.getElementById("codeMirrorContainer"),
//{
//value: `public class Main
//{
//    public static void main(String args[])
//    {
//        System.out.println("yesss sir");
//    }
//}`,
//    mode: "text/x-java",
//    theme: "dracula",
//    lineNumbers: true,
//    tabSize: 4,
//    indentUnit: 4,
//    lineWrapping: true,
//    autoCloseBrackets: true,
//    matchBrackets: true,
//    autoCloseTags: true,
//    indentWithTabs: true,
//    styleActiveLine: true,
//
//
//});

////// Run Button
////document.getElementById('runCodeBtn').addEventListener('click', () => {
////    const code = editor.getValue();
////
////    // Send to servlet
////    fetch('Compiler',
////    {
////        method: 'POST',
////        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
////        body: `code=${encodeURIComponent(code)}`
////
////    })
////    .then(response => response.text())
////    .then(output =>
////    {
////        document.getElementById('outputBox').textContent = output;
////    })
////    .catch(err => {
////        document.getElementById('outputBox').textContent = 'Error: ' + err;
////    });
////});
//
// frontend.js
// Initialize CodeMirror (keep your settings)
//const editor = CodeMirror(document.getElementById("codeMirrorContainer"), {
//value: `public class Main
//{
//    public static void main(String args[])
//   {
//        System.out.println("Hello,World");
//   }
//}`,
//    mode: "text/x-java",
//    theme: "dracula",
//    lineNumbers: true,
//    tabSize: 4,
//    indentUnit: 4,
//    lineWrapping: true,
//    autoCloseBrackets: true,
//    matchBrackets: true,
//    autoCloseTags: true,
//    indentWithTabs: true,
//    styleActiveLine: true,
//});
//
//const WS_PATH = "ws://localhost:8080/OnlineCodeCompiler/CodeSocket";
//let socket = new WebSocket(WS_PATH);
//
//const outputBox = document.getElementById("outputBox");
//
//socket.onopen = () =>
//{
//    outputBox.textContent = "[Connected to server]\n";
//};
//
//socket.onmessage = (event) =>
//{
//    const line = event.data.trim();
//
//    // Filter JVM noise
//    if (line.startsWith("NOTE: Picked up JDK_JAVA_OPTIONS")) return;
//
//    appendOutput(line);
//
//
//};
//
//socket.onerror = (err) => console.error("WebSocket error:", err);
//socket.onclose = () => appendOutput("[Disconnected]\n");
//
//document.getElementById("runCodeBtn").addEventListener("click", () =>
//{
//    outputBox.innerHTML = ""; // clear output
//    const code = editor.getValue();
//    socket.send("RUN:"+code);
//});
//
//// Append text to terminal
//function appendOutput(text)
//{
//    if (text === "process terminated")
//    {
//        appendSystemMessage("\n\n\n[Process terminated]");
//      // input.remove();
//        return;
//    }
//    else
//    {
//         createInputField();
//    }
//    const span = document.createElement("span");
//    span.textContent = text;
//    outputBox.appendChild(span);
//}
//
//function appendSystemMessage(msg)
//{
//    const span = document.createElement("span");
//    span.style.color = "red";
//    span.textContent = msg +"\n";
//    outputBox.appendChild(span);
//}
//
//// Create inline input in output box
//function createInputField()
//{
//
//    const input = document.createElement("input");
//    input.className = "terminal-input";
//    outputBox.appendChild(input);
//    input.focus();
//
//    input.addEventListener("keydown", (e) =>
//    {
//        if (e.key === "Enter")
//        {
//            const value = input.value;
//            socket.send("INPUT:"+ value);
//            appendOutput(value); // echo the typed input in terminal
//            input.remove(); // remove input field
//        }
//    });
//    scrollToBottom();
//}
//
//
//function scrollToBottom()
//{
//    outputBox.scrollTop = outputBox.scrollHeight;
//}

const editor = CodeMirror(document.getElementById("codeMirrorContainer"), {
    value: `public class Main
{
    public static void main(String args[])
    {
        System.out.println("yesss sir");
    }
}`,
    mode: "text/x-java",
    theme: "dracula",
    lineNumbers: true,
    tabSize: 4,
    indentUnit: 4,
    lineWrapping: true,
    autoCloseBrackets: true,
    matchBrackets: true,
    autoCloseTags: true,
    indentWithTabs: true,
    styleActiveLine: true,
});


const WS_PATH = "ws://localhost:8080/OnlineCodeCompiler/CodeSocket";
let socket = new WebSocket(WS_PATH);

const outputBox = document.getElementById("outputBox");

// keep track of active input
let currentInput = null;

socket.onopen = () => {
    outputBox.textContent = "[Connected to server]\n";
};

socket.onmessage = (event) => {
    const line = event.data.trim();

    // Filter JVM noise
    if (line.startsWith("NOTE: Picked up JDK_JAVA_OPTIONS")) return;

    appendOutput(line);
};

socket.onerror = (err) => console.error("WebSocket error:", err);
socket.onclose = () => appendOutput("[Disconnected]\n");

document.getElementById("runCodeBtn").addEventListener("click", () => {
    outputBox.innerHTML = ""; // clear output
    const code = editor.getValue();
    socket.send("RUN:" + code);
});

// Append text to terminal
function appendOutput(text) {
    text = text.trim();

    if (text === "process terminated") {
        appendSystemMessage("[Process terminated]");
        if (currentInput) {
            currentInput.remove();
            currentInput = null;
        }
        return;
    } else {
        createInputField();
    }

    const span = document.createElement("span");
    span.textContent = text + "\n";
    outputBox.appendChild(span);
    scrollToBottom();
}

function appendSystemMessage(msg) {
    const span = document.createElement("span");
    span.style.color = "red";
    span.textContent = msg + "";
    outputBox.appendChild(span);
}

// Create inline input in output box
function createInputField() {
    if (currentInput) return; // don't spawn multiple

    const input = document.createElement("input");
    input.className = "terminal-input";
    outputBox.appendChild(input);
    input.focus();

    currentInput = input;

    input.addEventListener("keydown", (e) => {
        if (e.key === "Enter") {
            const value = input.value;
            socket.send("INPUT:" + value);
            appendOutput(value); // echo typed input
            input.remove();
            currentInput = null;
        }
    });

    scrollToBottom();
}

function scrollToBottom() {
    outputBox.scrollTop = outputBox.scrollHeight;
}