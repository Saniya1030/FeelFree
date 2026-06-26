import { useState } from "react";
import "./App.css";

function App() {

  const savedName = localStorage.getItem("username");

  const [name,setName] = useState(savedName || "");
  const [started,setStarted] = useState(!!savedName);

  const [message,setMessage] = useState("");

  const [chat,setChat] = useState(
    savedName
    ?
    [
      {
        sender:"bot",
        text:`Hi ${savedName} 💙 I'm FeelFree. I'm happy you're here. How are you feeling today?`
      }
    ]
    :
    []
  );


  const startChat = ()=>{

    if(!name.trim()) return;

    localStorage.setItem(
      "username",
      name
    );

    setStarted(true);

    setChat([
      {
        sender:"bot",
        text:`Hi ${name} 💙 I'm FeelFree. I'm here to listen. How are you feeling today?`
      }
    ]);

  };



  const sendMessage = async()=>{

    if(!message.trim()) return;


    const userText = message;


    setChat(prev=>[
      ...prev,
      {
        sender:"user",
        text:userText
      }
    ]);


    setMessage("");


    try{

      const response = await fetch(
        "http://localhost:8080/api/chat",
        {

          method:"POST",

          headers:{
            "Content-Type":"application/json"
          },

          body:JSON.stringify({

            message:userText,

            userId:1

          })

        }
      );


      const data = await response.json();


      setChat(prev=>[
        ...prev,
        {
          sender:"bot",
          text:data.reply
        }
      ]);


    }

    catch(error){

      setChat(prev=>[
        ...prev,
        {
          sender:"bot",
          text:"I am having trouble connecting 💙"
        }
      ]);

    }


  };





  if(!started){

    return(

      <div className="welcome">


        <div className="card">


          <h1>
            🌙 FeelFree
          </h1>


          <p>
            Your safe space to share feelings 💙
          </p>


          <input

          placeholder="Enter your name"

          value={name}

          onChange={(e)=>setName(e.target.value)}

          />


          <button onClick={startChat}>
            Start Chat
          </button>


        </div>


      </div>

    )

  }




  return(

    <div className="app">


      <div className="chat">


        <div className="top">

          <h2>
            🌙 FeelFree
          </h2>

          <span>
            Hi {name} 💙
          </span>

        </div>




        <div className="messages">


        {
          chat.map((c,i)=>(

            <div

            key={i}

            className={
              c.sender==="user"
              ?
              "bubble user"
              :
              "bubble bot"
            }

            >

              {c.text}


            </div>


          ))
        }


        </div>




        <div className="inputArea">


          <input

          value={message}

          placeholder="Share your feelings..."

          onChange={(e)=>setMessage(e.target.value)}

          onKeyDown={(e)=>{

            if(e.key==="Enter")
            sendMessage();

          }}

          />


          <button onClick={sendMessage}>
            ➤
          </button>


        </div>


      </div>


    </div>

  )

}


export default App;