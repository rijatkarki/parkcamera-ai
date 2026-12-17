const {test}=require('node:test');
const assert=require('node:assert/strict');
const {events,replay,permit,clock,duration}=require('./engine');
const [enter,read,exit]=events;
test('Unreadable plate requires review',()=>assert.equal(replay([enter])[0].status,'Review needed'));
test('Duplicate arrival is ignored',()=>assert.equal(replay([enter,enter,read]).length,1));
test('Correction preserves entry time',()=>assert.equal(replay([enter,read])[0].start,1092));
test('An unknown plate does not imply a violation',()=>assert.equal(permit(read.plate,[],false),'Unverified'));
test('Guest can be confirmed',()=>assert.equal(replay(events,[],true)[0].status,'Visitor'));
test('Resident permit matches',()=>assert.equal(replay(events,[read.plate])[0].status,'Resident'));
test('Missing exit stays open',()=>assert.equal(replay([enter,read])[0].minutes,null));
test('Different plate cannot close a visit',()=>assert.equal(replay([enter,read,{...exit,plate:'DEMO-999'}])[0].end,null));
test('Elapsed time and labels',()=>{
 const v=replay(events)[0];
 assert.equal(clock(v.start),'6:12 PM');assert.equal(clock(v.end),'8:47 PM');
 assert.equal(v.minutes,155);assert.equal(duration(v.minutes),'2h 35m');
});
