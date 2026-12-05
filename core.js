(function(root){
  const api={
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
