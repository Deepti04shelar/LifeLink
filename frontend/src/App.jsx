import React, { useEffect, useState } from "react";
import { Routes, Route, Link, NavLink, useNavigate, useLocation } from "react-router-dom";
import {
  Activity, ArrowRight, Heart, Droplet, Users, Search, Menu, X, ShieldCheck,
  MapPin, Phone, Mail, Clock3, LogOut, LayoutDashboard, UserRound, ClipboardList,
  PlusCircle, CheckCircle2, AlertCircle, RefreshCw, HandHeart, Hospital, ChevronRight
} from "lucide-react";
import { authApi, donorApi, requestApi, adminApi, getErrorMessage } from "./api";

const GROUPS = ["A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"];
const readUser = () => {
  try { return JSON.parse(localStorage.getItem("lifelink_user") || "null"); } catch { return null; }
};
const saveSession = (token, user) => {
  localStorage.setItem("lifelink_token", token);
  localStorage.setItem("lifelink_user", JSON.stringify(user));
};
const clearSession = () => {
  localStorage.removeItem("lifelink_token");
  localStorage.removeItem("lifelink_user");
};
function Notice({ type="success", children }) {
  if (!children) return null;
  return <div className={`notice ${type}`}><AlertCircle size={17}/><span>{children}</span></div>;
}
function PageTitle({ eyebrow, title, subtitle }) {
  return <div className="page-title"><span className="eyebrow">{eyebrow}</span><h1>{title}</h1>{subtitle && <p>{subtitle}</p>}</div>;
}
function Brand() {
  return <Link to="/" className="brand"><span className="brand-mark"><Droplet fill="currentColor" size={23}/></span><span>Life<span>Link</span><small>EVERY DROP MATTERS</small></span></Link>;
}
function Navbar() {
  const [open,setOpen]=useState(false);
  const user=readUser(), nav=useNavigate(), location=useLocation();
  useEffect(()=>setOpen(false),[location.pathname]);
  const logout=()=>{clearSession();nav("/");};
  return <header className="navbar"><div className="container nav-inner">
    <Brand/><button className="mobile-toggle" onClick={()=>setOpen(!open)} aria-label="Toggle menu">{open?<X/>:<Menu/>}</button>
    <nav className={open?"nav-links show":"nav-links"}>
      <NavLink to="/">Home</NavLink><NavLink to="/find-donors">Find Donors</NavLink><NavLink to="/about">About</NavLink><NavLink to="/contact">Contact</NavLink>
      {user ? <><NavLink to="/dashboard">Dashboard</NavLink><button className="nav-logout" onClick={logout}><LogOut size={15}/> Logout</button></> :
      <><Link className="nav-login" to="/login">Log in</Link><Link className="btn btn-small" to="/register">Join LifeLink <ArrowRight size={15}/></Link></>}
    </nav>
  </div></header>;
}
function Footer() {
  return <footer className="footer"><div className="container footer-grid"><div><Brand/><p>Connecting generous donors with people who need blood. A little help can make a life-changing difference.</p></div><div><b>Explore</b><Link to="/find-donors">Find donors</Link><Link to="/register">Become a donor</Link><Link to="/about">About LifeLink</Link></div><div><b>Get in touch</b><span><Mail size={15}/> support@lifelink.example</span><span><MapPin size={15}/> Pune, Maharashtra</span></div></div><div className="container copyright">© {new Date().getFullYear()} LifeLink. Built to connect people and save time in emergencies.</div></footer>;
}
function Layout({children}) { return <><Navbar/><main>{children}</main><Footer/></>; }
function Home() {
 return <Layout>
  <section className="hero"><div className="container hero-grid"><div className="hero-copy"><span className="eyebrow"><span className="live-dot"/> A COMMUNITY THAT CARES</span><h1>Every drop counts.<br/>Every <em>life</em> matters.</h1><p>LifeLink brings blood donors and people in need closer together. Search for available donors or register to become someone's helping hand.</p><div className="hero-actions"><Link className="btn" to="/find-donors"><Search size={18}/> Find a donor</Link><Link className="btn btn-outline" to="/register"><HandHeart size={18}/> Become a donor</Link></div><div className="hero-trust"><div className="avatar-stack"><i>♥</i><i>+</i><i>♥</i></div><span><b>One community. One purpose.</b><small>Helping people find a connection when it matters.</small></span></div></div>
  <div className="hero-art"><div className="art-glow"/><div className="pulse-card"><span className="pulse-label"><Activity size={15}/> THE POWER TO HELP</span><div className="drop-orbit"><div className="big-drop"><Heart fill="white" size={64}/></div></div><div className="pulse-line"><span/><span/><span/><span/><span/><span/><span/><span/><span/></div><div className="art-bottom"><b>Be someone's reason to smile.</b><small>Your willingness can make a difference.</small></div></div><div className="floating-note"><Heart fill="currentColor" size={17}/><span><b>Give hope</b><small>One donation at a time</small></span></div></div></div></section>
  <section className="feature-strip"><div className="container feature-grid"><Feature icon={<Droplet/>} title="Donate blood" text="Offer help to someone in need."/><Feature icon={<Search/>} title="Find donors" text="Search by blood group and city."/><Feature icon={<ShieldCheck/>} title="Stay connected" text="Coordinate through one platform."/></div></section>
  <section className="section container"><div className="section-heading"><span className="eyebrow">HOW IT WORKS</span><h2>Small steps. <em>Real impact.</em></h2><p>LifeLink makes it easier to connect donors and recipients.</p></div><div className="steps-grid"><Step n="01" title="Create an account" text="Register as a donor or recipient with your basic details."/><Step n="02" title="Connect with people" text="Search for matching donors or view pending blood requests."/><Step n="03" title="Make a difference" text="Respond to requests and coordinate directly." /></div></section>
  <section className="cta-band"><div className="container cta-inner"><div><span className="eyebrow light">YOUR HELP MATTERS</span><h2>Someone out there needs<br/>a helping hand.</h2></div><Link to="/register" className="btn btn-white">Join the LifeLink community <ArrowRight size={17}/></Link></div></section>
 </Layout>;
}
function Feature({icon,title,text}) {return <div className="feature"><span className="feature-icon">{icon}</span><div><b>{title}</b><p>{text}</p></div></div>}
function Step({n,title,text}) {return <article className="step"><span>{n}</span><h3>{title}</h3><p>{text}</p></article>}
function AuthShell({children,caption}) {return <Layout><section className="auth-wrap"><div className="auth-aside"><Brand/><div><span className="eyebrow light">TOGETHER, WE CAN</span><h2>Turn compassion<br/>into <em>action.</em></h2><p>Join a community built around helping people connect when blood is needed.</p></div><div className="aside-bottom"><Heart size={18} fill="currentColor"/> Every drop matters.</div></div><div className="auth-panel">{children}</div></section></Layout>}
function Register() {
 const nav=useNavigate(),[form,setForm]=useState({name:"",email:"",password:"",role:"RECIPIENT"}),[error,setError]=useState(""),[busy,setBusy]=useState(false);
 const change=e=>setForm({...form,[e.target.name]:e.target.value});
 const submit=async e=>{e.preventDefault();setError("");if(form.password.length<8){setError("Password must contain at least 8 characters.");return;}setBusy(true);try{await authApi.register(form);nav("/login",{state:{message:"Account created successfully. Please log in."}});}catch(err){setError(getErrorMessage(err));}finally{setBusy(false);}};
 return <AuthShell><span className="eyebrow">GET STARTED</span><h1>Create your account</h1><p className="muted">Be part of a community that makes a difference.</p><Notice type="error">{error}</Notice><form onSubmit={submit} className="form">
  <label>Full name<input name="name" value={form.name} onChange={change} placeholder="Enter your full name" minLength="2" maxLength="50" required/></label>
  <label>Email address<input type="email" name="email" value={form.email} onChange={change} placeholder="you@example.com" required/></label>
  <label>Password<input type="password" name="password" value={form.password} onChange={change} placeholder="At least 8 characters" minLength="8" required/></label>
  <label>I want to<select name="role" value={form.role} onChange={change}><option value="RECIPIENT">Receive blood (Recipient)</option><option value="DONOR">Donate blood (Donor)</option></select></label>
  <button className="btn btn-full" disabled={busy}>{busy?"Creating account...":"Create account"} <ArrowRight size={17}/></button>
 </form><p className="auth-switch">Already registered? <Link to="/login">Log in</Link></p></AuthShell>;
}
function Login() {
 const nav=useNavigate(),loc=useLocation(),[form,setForm]=useState({email:"",password:""}),[role,setRole]=useState("RECIPIENT"),[error,setError]=useState(""),[busy,setBusy]=useState(false);
 const submit=async e=>{e.preventDefault();setError("");setBusy(true);try{const res=await authApi.login(form);saveSession(res.data.token,{email:form.email,role});nav("/dashboard");}catch(err){setError(getErrorMessage(err));}finally{setBusy(false);}};
 return <AuthShell><span className="eyebrow">WELCOME BACK</span><h1>Log in to LifeLink</h1><p className="muted">Continue your journey of making a difference.</p>{loc.state?.message&&<Notice>{loc.state.message}</Notice>}<Notice type="error">{error}</Notice><form onSubmit={submit} className="form">
  <label>Email address<input type="email" value={form.email} onChange={e=>setForm({...form,email:e.target.value})} placeholder="you@example.com" required/></label>
  <label>Password<input type="password" value={form.password} onChange={e=>setForm({...form,password:e.target.value})} placeholder="Enter your password" required/></label>
  <label>Account type<select value={role} onChange={e=>setRole(e.target.value)}><option value="RECIPIENT">Recipient</option><option value="DONOR">Donor</option><option value="ADMIN">Admin</option></select></label>
  <p className="field-help">Choose the role assigned to your account. Admin accounts must be created in the backend/database.</p>
  <button className="btn btn-full" disabled={busy}>{busy?"Logging in...":"Log in"} <ArrowRight size={17}/></button>
 </form><p className="auth-switch">New to LifeLink? <Link to="/register">Create an account</Link></p></AuthShell>;
}
function FindDonors() {
 const [form,setForm]=useState({bloodGroup:"",city:""}),[items,setItems]=useState([]),[error,setError]=useState(""),[searched,setSearched]=useState(false),[busy,setBusy]=useState(false);
 const submit=async e=>{e.preventDefault();setBusy(true);setError("");setSearched(true);try{const r=await donorApi.search(form.bloodGroup,form.city.trim());setItems(r.data||[]);}catch(err){setItems([]);setError(getErrorMessage(err));}finally{setBusy(false);}};
 return <Layout><section className="section container page-section"><PageTitle eyebrow="FIND A DONOR" title={<>Find a match. <em>Offer hope.</em></>} subtitle="Search available donors using the blood group and city required."/></section><section className="container search-panel"><form className="search-form" onSubmit={submit}><label>Blood group<select required value={form.bloodGroup} onChange={e=>setForm({...form,bloodGroup:e.target.value})}><option value="">Select blood group</option>{GROUPS.map(g=><option key={g}>{g}</option>)}</select></label><label>City<input required value={form.city} onChange={e=>setForm({...form,city:e.target.value})} placeholder="Enter city (e.g. Pune)"/></label><button className="btn" disabled={busy}><Search size={17}/>{busy?"Searching...":"Search donors"}</button></form></section><section className="container results-section"><Notice type="error">{error}</Notice>{searched&&!busy&&<><div className="results-heading"><h2>Search results</h2><span>{items.length} donor{items.length===1?"":"s"} found</span></div>{items.length? <div className="donor-grid">{items.map(d=><DonorCard key={d.donorId} donor={d}/>)}</div>:<div className="empty-state"><Droplet size={30}/><h3>No available donors found</h3><p>Try another blood group or city. Only available donors matching both fields are returned.</p></div>}</>}</section></Layout>;
}
function DonorCard({donor}) {return <article className="donor-card"><div className="donor-card-top"><span className="blood-badge">{donor.bloodGroup}</span><span className="status available">Available</span></div><h3>{donor.name}</h3><p><MapPin size={15}/>{donor.area?`${donor.area}, `:""}{donor.city}</p><small>Donor ID: {donor.donorId}</small></article>}
function DonorProfile() {
 const [profile,setProfile]=useState({bloodGroup:"",city:"",area:"",available:true}),[exists,setExists]=useState(false),[error,setError]=useState(""),[message,setMessage]=useState(""),[busy,setBusy]=useState(false);
 const load=async()=>{try{const r=await donorApi.profile();setProfile({bloodGroup:r.data.bloodGroup||"",city:r.data.city||"",area:r.data.area||"",available:!!r.data.available});setExists(true);}catch(e){if(e?.response?.status===404||e?.response?.status===500){setExists(false);}else setError(getErrorMessage(e));}};
 useEffect(()=>{load();},[]);
 const submit=async e=>{e.preventDefault();setBusy(true);setError("");setMessage("");try{if(exists)await donorApi.updateProfile({bloodGroup:profile.bloodGroup,city:profile.city,area:profile.area,available:profile.available});else await donorApi.createProfile(profile);setExists(true);setMessage("Your donor profile has been saved.");}catch(err){setError(getErrorMessage(err));}finally{setBusy(false);}};
 const toggle=async()=>{try{const r=await donorApi.availability(!profile.available);setProfile({...profile,available:r.data.available});setMessage("Availability updated.");setError("");}catch(err){setError(getErrorMessage(err));}};
 return <Layout><section className="container section narrow"><PageTitle eyebrow="DONOR PROFILE" title="Your donor details" subtitle="Keep your blood group and location up to date so recipients can find you."/><Notice type="error">{error}</Notice><Notice>{message}</Notice><form className="panel form" onSubmit={submit}><label>Blood group<select required value={profile.bloodGroup} onChange={e=>setProfile({...profile,bloodGroup:e.target.value})}><option value="">Select blood group</option>{GROUPS.map(g=><option key={g}>{g}</option>)}</select></label><label>City<input required value={profile.city} onChange={e=>setProfile({...profile,city:e.target.value})} placeholder="e.g. Pune"/></label><label>Area<input required value={profile.area} onChange={e=>setProfile({...profile,area:e.target.value})} placeholder="e.g. Chinchwad"/></label><button className="btn btn-full" disabled={busy}>{busy?"Saving...":exists?"Update profile":"Create donor profile"}</button></form>{exists&&<div className="panel availability-panel"><div><b>Donor availability</b><p className="muted">Control whether you appear in donor search results.</p></div><button className={`btn ${profile.available?"btn-dark":"btn-outline"}`} onClick={toggle}>{profile.available?"Available — turn off":"Not available — turn on"}</button></div>}</section></Layout>;
}
function Dashboard() {
 const user=readUser(); const nav=useNavigate();
 if(!user)return <NavigateLogin/>;
 if(user.role==="ADMIN")return <AdminDashboard/>;
 if(user.role==="DONOR")return <DonorDashboard/>;
 return <RecipientDashboard/>;
}
function NavigateLogin(){const nav=useNavigate();useEffect(()=>nav("/login",{replace:true}),[]);return null;}
function DonorDashboard() {
 const [profile,setProfile]=useState(null),[requests,setRequests]=useState([]),[error,setError]=useState(""),[message,setMessage]=useState(""),[busy,setBusy]=useState(false);
 const load=async()=>{setError("");try{const [p,r]=await Promise.all([donorApi.profile(),requestApi.pending()]);setProfile(p.data);setRequests(r.data||[]);}catch(e){setError(getErrorMessage(e));}};
 useEffect(()=>{load();},[]);
 const respond=async(id,status)=>{setBusy(true);setError("");setMessage("");try{await requestApi.respond(id,status);setMessage(`Your ${status.toLowerCase()} response was submitted.`);await load();}catch(e){setError(getErrorMessage(e));}finally{setBusy(false);}};
 return <Layout><section className="container section"><PageTitle eyebrow="DONOR SPACE" title="Your dashboard" subtitle={`Welcome back, ${readUser()?.email || "donor"}. Your time and kindness can make a difference.`}/><Notice type="error">{error}</Notice><Notice>{message}</Notice><div className="stats-grid"><Stat icon={<Droplet/>} value={profile?.bloodGroup||"—"} label="Your blood group"/><Stat icon={<MapPin/>} value={profile?.city||"—"} label="Your city"/><Stat icon={<Activity/>} value={profile?profile.available?"Available":"Unavailable":"—"} label="Donor status"/></div>{!profile&&<div className="panel inline-callout"><div><h3>Complete your donor profile</h3><p>Add your blood group and location before responding to requests.</p></div><Link className="btn" to="/donor-profile">Set up profile</Link></div>}<div className="section-heading left"><span className="eyebrow">COMMUNITY REQUESTS</span><h2>Pending blood requests</h2><p>Review requests and respond if you are willing and eligible to help.</p></div><div className="request-grid">{requests.map(r=><RequestCard key={r.requestId} request={r} actions={<><button disabled={busy||!profile} className="btn btn-small" onClick={()=>respond(r.requestId,"ACCEPTED")}>Accept</button><button disabled={busy||!profile} className="btn btn-small btn-outline" onClick={()=>respond(r.requestId,"REJECTED")}>Decline</button></>}/>)}</div>{!requests.length&&<div className="empty-state"><ClipboardList size={30}/><h3>No pending requests right now</h3><p>New requests for your community will appear here.</p><button className="btn btn-outline" onClick={load}><RefreshCw size={15}/> Refresh</button></div>}</section></Layout>;
}
function RecipientDashboard() {
 const [requests,setRequests]=useState([]),[error,setError]=useState(""),[busy,setBusy]=useState(false);
 const load=async()=>{try{const r=await requestApi.mine();setRequests(r.data||[]);setError("");}catch(e){setError(getErrorMessage(e));}};
 useEffect(()=>{load();},[]);
 const cancel=async id=>{setBusy(true);try{await requestApi.cancel(id);await load();}catch(e){setError(getErrorMessage(e));}finally{setBusy(false);}};
 return <Layout><section className="container section"><PageTitle eyebrow="RECIPIENT SPACE" title="Your dashboard" subtitle="Track your blood requests and stay updated on their status."/><Notice type="error">{error}</Notice><div className="dashboard-actions"><Link to="/request-blood" className="btn"><PlusCircle size={17}/> Create blood request</Link><Link to="/find-donors" className="btn btn-outline"><Search size={17}/> Find donors</Link></div><div className="section-heading left"><span className="eyebrow">YOUR ACTIVITY</span><h2>My blood requests</h2></div><div className="request-grid">{requests.map(r=><RequestCard key={r.requestId} request={r} actions={r.status==="PENDING"?<button className="btn btn-small btn-outline" disabled={busy} onClick={()=>cancel(r.requestId)}>Cancel request</button>:null}/>)}</div>{!requests.length&&<div className="empty-state"><ClipboardList size={30}/><h3>You haven't created a request</h3><p>Create a request to let matching donors in your city know that help is needed.</p><Link className="btn" to="/request-blood">Create request</Link></div>}</section></Layout>;
}
function Stat({icon,value,label}) {return <div className="stat-card"><span>{icon}</span><div><b>{value}</b><small>{label}</small></div></div>}
function RequestCard({request,actions}) {return <article className="request-card"><div className="request-card-head"><span className="blood-badge">{request.bloodGroup}</span><span className={`status ${String(request.status).toLowerCase()}`}>{request.status}</span></div><h3>{request.hospitalName}</h3><p><MapPin size={15}/>{request.city}</p><p><Users size={15}/>{request.unitsRequired} unit(s) required</p>{request.recipientName&&<small>Requested by {request.recipientName}</small>}<div className="request-actions">{actions}</div></article>}
function BloodRequestForm() {
 const nav=useNavigate(),[form,setForm]=useState({bloodGroup:"",city:"",hospitalName:"",unitsRequired:1}),[error,setError]=useState(""),[busy,setBusy]=useState(false);
 const submit=async e=>{e.preventDefault();setBusy(true);setError("");try{await requestApi.create({...form,unitsRequired:Number(form.unitsRequired)});nav("/dashboard");}catch(err){setError(getErrorMessage(err));}finally{setBusy(false);}};
 return <Layout><section className="container section narrow"><PageTitle eyebrow="REQUEST BLOOD" title={<>Ask for help. <em>Find hope.</em></>} subtitle="Share the details of the blood requirement. Matching available donors in your city can be notified by the backend."/><Notice type="error">{error}</Notice><form className="panel form" onSubmit={submit}><label>Required blood group<select required value={form.bloodGroup} onChange={e=>setForm({...form,bloodGroup:e.target.value})}><option value="">Select blood group</option>{GROUPS.map(g=><option key={g}>{g}</option>)}</select></label><label>City<input required maxLength="50" value={form.city} onChange={e=>setForm({...form,city:e.target.value})} placeholder="City where blood is required"/></label><label>Hospital name<input required maxLength="100" value={form.hospitalName} onChange={e=>setForm({...form,hospitalName:e.target.value})} placeholder="Enter hospital name"/></label><label>Units required<input type="number" min="1" value={form.unitsRequired} onChange={e=>setForm({...form,unitsRequired:e.target.value})} required/></label><button className="btn btn-full" disabled={busy}>{busy?"Submitting...":"Submit blood request"} <ArrowRight size={17}/></button></form></section></Layout>;
}
function AdminDashboard() {
 const [stats,setStats]=useState(null),[users,setUsers]=useState([]),[donors,setDonors]=useState([]),[requests,setRequests]=useState([]),[error,setError]=useState(""),[busy,setBusy]=useState(false);
 const load=async()=>{setError("");try{const [s,u,d,r]=await Promise.all([adminApi.dashboard(),adminApi.users(),adminApi.donors(),adminApi.requests()]);setStats(s.data);setUsers(u.data||[]);setDonors(d.data||[]);setRequests(r.data||[]);}catch(e){setError(getErrorMessage(e));}};
 useEffect(()=>{load();},[]);
 const update=async(id,status)=>{setBusy(true);try{await adminApi.updateRequest(id,status);await load();}catch(e){setError(getErrorMessage(e));}finally{setBusy(false);}};
 return <Layout><section className="container section"><PageTitle eyebrow="ADMINISTRATION" title="Platform overview" subtitle="Monitor users, donors and blood requests across LifeLink."/><Notice type="error">{error}</Notice><div className="stats-grid admin-stats"><Stat icon={<Users/>} value={stats?.totalUsers??"—"} label="Registered users"/><Stat icon={<Heart/>} value={stats?.totalDonors??"—"} label="Donors"/><Stat icon={<ClipboardList/>} value={stats?.totalBloodRequests??"—"} label="Blood requests"/><Stat icon={<Clock3/>} value={stats?.pendingRequests??"—"} label="Pending requests"/></div><div className="admin-block"><div className="section-heading left"><span className="eyebrow">MANAGEMENT</span><h2>Blood requests</h2></div><DataTable headers={["ID","Recipient","Blood group","City","Hospital","Units","Status","Action"]} rows={requests.map(r=>[r.requestId,r.recipientName,r.bloodGroup,r.city,r.hospitalName,r.unitsRequired,<span className={`status ${String(r.status).toLowerCase()}`}>{r.status}</span>,r.status==="PENDING"?<div className="table-actions"><button disabled={busy} onClick={()=>update(r.requestId,"ACCEPTED")}>Accept</button><button disabled={busy} onClick={()=>update(r.requestId,"REJECTED")}>Reject</button></div>:"—"])}/></div><div className="admin-block"><div className="section-heading left"><span className="eyebrow">COMMUNITY</span><h2>Registered donors</h2></div><DataTable headers={["Name","Email","Blood group","City","Area","Availability"]} rows={donors.map(d=>[d.name,d.email,d.bloodGroup,d.city,d.area,<span className={`status ${d.available?"available":"unavailable"}`}>{d.available?"Available":"Unavailable"}</span>])}/></div><div className="admin-block"><div className="section-heading left"><span className="eyebrow">ACCOUNTS</span><h2>Registered users</h2></div><DataTable headers={["Name","Email","Role"]} rows={users.map(u=>[u.name,u.email,u.role])}/></div></section></Layout>;
}
function DataTable({headers,rows}) {return <div className="table-wrap"><table><thead><tr>{headers.map(h=><th key={h}>{h}</th>)}</tr></thead><tbody>{rows.length?rows.map((row,i)=><tr key={i}>{row.map((v,j)=><td key={j}>{v}</td>)}</tr>):<tr><td colSpan={headers.length} className="table-empty">No records available.</td></tr>}</tbody></table></div>}
function About(){return <Layout><section className="container section narrow"><PageTitle eyebrow="ABOUT LIFELINK" title={<>Connecting people.<br/><em>Supporting hope.</em></>} subtitle="LifeLink is an emergency blood donor coordination project designed to make it easier to connect people who need blood with willing donors."/><div className="panel prose"><h2>Our purpose</h2><p>Finding a suitable blood donor can be difficult during an emergency. LifeLink provides a simple place where recipients can create blood requests and donors can find pending requests or be discovered through blood group and city searches.</p><h2>How the platform works</h2><p>Users register as donors or recipients. Donors create a profile with their blood group and location and control their availability. Recipients can search for available donors or create a blood request. Admin users can review platform information and update request statuses.</p><p className="disclaimer">LifeLink is a coordination tool, not a medical service. Donor eligibility, compatibility and transfusion decisions must always be confirmed by qualified healthcare professionals.</p></div></section></Layout>}
function Contact(){const [sent,setSent]=useState(false);return <Layout><section className="container section narrow"><PageTitle eyebrow="CONTACT" title="We're here to help." subtitle="For this project demo, you can reach the project team using the details below."/><div className="contact-grid"><div className="panel contact-card"><Mail/><h3>Email</h3><p>support@lifelink.example</p><small>Replace this demo address with your real support email.</small></div><div className="panel contact-card"><MapPin/><h3>Location</h3><p>Pune, Maharashtra</p><small>LifeLink project demonstration.</small></div></div><div className="panel prose"><h3>Important note</h3><p>If someone needs blood urgently, contact the hospital or local blood bank directly. LifeLink helps coordinate donor connections but does not replace emergency medical services.</p></div></section></Layout>}
function NotFound(){return <Layout><section className="container section empty-state"><h1>Page not found</h1><Link to="/" className="btn">Back to home</Link></section></Layout>}
export default function App(){
 return <Routes>
  <Route path="/" element={<Home/>}/><Route path="/register" element={<Register/>}/><Route path="/login" element={<Login/>}/>
  <Route path="/find-donors" element={<FindDonors/>}/><Route path="/dashboard" element={<Dashboard/>}/>
  <Route path="/donor-profile" element={<DonorProfile/>}/><Route path="/request-blood" element={<BloodRequestForm/>}/>
  <Route path="/about" element={<About/>}/><Route path="/contact" element={<Contact/>}/><Route path="*" element={<NotFound/>}/>
 </Routes>;
}