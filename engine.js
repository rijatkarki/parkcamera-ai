function clock(n) {
  return (Math.floor(n/60)%12||12)+':'+String(n%60).padStart(2,'0')+(n<720?' AM':' PM');
}
function duration(minutes) {
  return (minutes>=60 ? Math.floor(minutes/60)+'h ':'')+minutes%60+'m';
}
function permit(plate,residents,guest) {
  if(!plate) return 'Review needed';
  if(residents.includes(plate)) return 'Resident';
  return guest?'Visitor':'Unverified';
}
// Replay one fixed crossing ID. Corrected reads update the existing visit.
function replay(events,residents=[],guest=false) {
  const visits=new Map();
  for(const e of events) {
    const v=visits.get(e.id);
    if(e.kind==='entry' && !v) visits.set(e.id,{start:e.at,plate:e.plate||'',end:null});
    if(!v || v.end!==null || e.at<v.start) continue;
    if(e.kind==='read' && e.plate) v.plate=e.plate;
    if(e.kind==='exit' && e.plate && e.plate===v.plate) v.end=e.at;
  }
  return [...visits.values()].map(v=>({...v,status:permit(v.plate,residents,guest),
    minutes:v.end===null?null:v.end-v.start}));
}
const events=[
  {kind:'entry',id:'B-042',at:1092,plate:''},
  {kind:'read',id:'B-042',at:1093,plate:'DEMO-042'},
  {kind:'exit',id:'B-042',at:1247,plate:'DEMO-042'}
];
if(typeof module!=='undefined') module.exports={events,replay,permit,clock,duration};
