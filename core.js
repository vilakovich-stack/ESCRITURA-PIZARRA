(function(root){
  const copy=value=>JSON.parse(JSON.stringify(value));
  const distance=(p,a,b)=>{const dx=b.x-a.x,dy=b.y-a.y,t=Math.max(0,Math.min(1,((p.x-a.x)*dx+(p.y-a.y)*dy)/(dx*dx+dy*dy||1)));return Math.hypot(p.x-a.x-t*dx,p.y-a.y-t*dy)};
  const cross=(a,b,c)=>(b.x-a.x)*(c.y-a.y)-(b.y-a.y)*(c.x-a.x);
  function segmentDistance(a,b,c,d){const ac=cross(a,b,c),ad=cross(a,b,d),ca=cross(c,d,a),cb=cross(c,d,b);if(ac*ad<=0&&ca*cb<=0&&Math.max(Math.min(a.x,b.x),Math.min(c.x,d.x))<=Math.min(Math.max(a.x,b.x),Math.max(c.x,d.x))&&Math.max(Math.min(a.y,b.y),Math.min(c.y,d.y))<=Math.min(Math.max(a.y,b.y),Math.max(c.y,d.y)))return 0;return Math.min(distance(a,c,d),distance(b,c,d),distance(c,a,b),distance(d,a,b))}
  const api={
    penButtonGestures(action,schedule=setTimeout,cancel=clearTimeout){let down=false,held=false,second=false,holdTimer=null,singleTimer=null;const clearHold=()=>{if(holdTimer!==null)cancel(holdTimer);holdTimer=null};return {
      down(){if(down)return;down=true;held=false;second=singleTimer!==null;if(singleTimer!==null)cancel(singleTimer);singleTimer=null;holdTimer=schedule(()=>{holdTimer=null;held=true;second=false;action('holdStart')},500)},
      up(){if(!down)return;down=false;clearHold();if(held){held=false;second=false;action('holdEnd')}else if(second){second=false;action('double')}else singleTimer=schedule(()=>{singleTimer=null;action('single')},320)},
      reset(){down=false;second=false;clearHold();if(singleTimer!==null)cancel(singleTimer);singleTimer=null;if(held){held=false;action('holdEnd')}}
    }},
    captureStart(state){return {loaded:copy(state.loaded),players:state.players.map(p=>{const out={id:p.id,sourceId:p.sourceId,team:p.team,active:p.active,x:p.x,y:p.y};if(p.half)out.half=copy(p.half);if(p.slotPos)out.slotPos=p.slotPos;return out}),ball:copy(state.ball)}},
    restoreStart(state,saved){if(!saved||JSON.stringify(saved.loaded)!==JSON.stringify(state.loaded))return false;const match=p=>saved.players.find(s=>s.team===p.team&&(s.id===p.id||(s.sourceId&&s.sourceId===p.sourceId)));if(!state.players.some(match))return false;for(const p of state.players){const s=match(p);if(!s){p.active=false;continue}p.active=s.active;if(s.slotPos)p.slotPos=s.slotPos;else delete p.slotPos;if(state.mode==='half'){if(s.half)p.half=copy(s.half)}else{p.x=s.x;p.y=s.y}}if(state.mode==='half'){if(saved.ball.half)state.ball.half=copy(saved.ball.half)}else{state.ball.x=saved.ball.x;state.ball.y=saved.ball.y}return true},
    eraseStrokes(strokes,mode,from,to,rx,ry){const scale=p=>({x:p.x/rx,y:p.y/ry}),a=scale(from),b=scale(to);return strokes.filter(s=>{if(s.mode!==mode||!s.points.length)return true;for(let i=0;i<s.points.length;i++){const c=scale(s.points[i]),d=scale(s.points[Math.min(i+1,s.points.length-1)]);if(segmentDistance(a,b,c,d)<=1)return false}return true})},
    clickGesture(single,double,schedule=setTimeout,cancel=clearTimeout){let timer=null;return {press(){if(timer!==null){cancel(timer);timer=null;double()}else timer=schedule(()=>{timer=null;single()},320)},reset(){if(timer!==null)cancel(timer);timer=null}}},
    courtPoint(clientX,clientY,rect,w,h){return {x:Math.max(0,Math.min(100,((clientX-rect.left)/rect.width*(w+6)-3)/w*100)),y:Math.max(0,Math.min(100,((clientY-rect.top)/rect.height*(h+6)-3)/h*100))}},
    placeOnCourt(player,mode,point){player.active=true;if(mode==='half')player.half={x:point.x,y:point.y};else{player.x=point.x;player.y=point.y}},
    benchPlayer(player){player.active=false},
    substitute(players,outId,inId){
      const outgoing=players.find(p=>String(p.id)===String(outId));
      const incoming=players.find(p=>String(p.id)===String(inId));
      if(!outgoing||!incoming||!outgoing.active||incoming.active||outgoing.team!==incoming.team)return false;
      incoming.x=outgoing.x;incoming.y=outgoing.y;
      if(outgoing.half)incoming.half={...outgoing.half};else delete incoming.half;
      incoming.slotPos=outgoing.slotPos||outgoing.pos;
      incoming.active=true;outgoing.active=false;delete outgoing.slotPos;
      return true;
    },
    formation(players,team,system){
      const defenders=players.filter(p=>p.team===team&&p.active&&p.pos!=='POR');
      const slots=system==='5:1'?[[15,39],[32,46],[50,48],[68,46],[85,39],[50,67]]:[[12,34],[27,43],[43,49],[59,49],[75,43],[88,34]];
      defenders.forEach((p,i)=>{const slot=slots[i%6];p.half={x:slot[0],y:Math.min(85,slot[1]+Math.floor(i/6)*13)};p.x=team?100-slot[1]*.6:slot[1]*.6;p.y=slot[0]});
      players.filter(p=>p.team===team&&p.active&&p.pos==='POR').forEach((p,i)=>{p.half={x:50+i*8,y:10};p.x=team?94:6;p.y=50+i*8});
    },
    mirror(players,ball,mode){
      for(const p of players){if(mode==='half'){if(p.half)p.half.x=100-p.half.x}else p.x=100-p.x}
      if(mode==='half'){if(ball.half)ball.half.x=100-ball.half.x}else ball.x=100-ball.x;
    }
  };
  if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.BoardLogic=api;
})(globalThis);
